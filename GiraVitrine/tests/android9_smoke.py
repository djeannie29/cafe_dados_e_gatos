#!/usr/bin/env python3
"""Validação do APK em um emulador Android 9 descartável, com a API do editor aberta pela TV."""

import argparse
import base64
import http.client
import json
import re
import socket
import subprocess
import time
import xml.etree.ElementTree as ET

APP = 'br.com.cafecomdadosegatos.tvdeofertas'
NAMES = {'Pão francês', 'Bolo de cenoura', 'Café com pão na chapa'}
PNG = 'iVBORw0KGgoAAAANSUhEUgAAAAQAAAADCAIAAAA7ljmRAAAAFElEQVR4nGN8s8aTAQaYGJAACgcARsQB58YaSmoAAAAASUVORK5CYII='
ART_16_9 = 'iVBORw0KGgoAAAANSUhEUgAAABAAAAAJCAIAAAC0SDtlAAAAF0lEQVR4nGNUcO9iIAUwkaR6VAOtNAAAriYBA+YmXnQAAAAASUVORK5CYII='



def adb(*args, data=None, check=True, timeout=45):
    return subprocess.run(
        [options.adb, '-s', options.serial, *args], input=data if data is not None else b"",
        capture_output=True, check=check, timeout=timeout,
    ).stdout


def shell(*args):
    return adb('shell', *args).decode(errors='replace').strip()


def key(name):
    shell('input', 'dpad', 'keyevent', 'KEYCODE_' + name)


def texts():
    if options.probe:
        result = shell('am', 'instrument', '-w', 'br.com.cafecomdadosegatos.tvprobe/.Probe')
        for line in result.splitlines():
            if line.startswith('INSTRUMENTATION_RESULT: screenjson='):
                return set(json.loads(line.split('=', 1)[1]))
        raise AssertionError(result)
    path = '/sdcard/tv-ofertas-test.xml'
    shell('rm', '-f', path)
    adb('shell', 'uiautomator', 'dump', path, check=False)
    raw = adb('exec-out', 'cat', path, check=False)
    if not raw.startswith(b'<?xml'):
        return set()
    return {node.attrib['text'] for node in ET.fromstring(raw).iter('node') if node.get('text')}


def wait_text(wanted, seconds=18):
    end = time.monotonic() + seconds
    current = set()
    while time.monotonic() < end:
        current = texts()
        if wanted.casefold() in {value.casefold() for value in current}:
            return current
        time.sleep(0.1)
    raise AssertionError((wanted, current))


def launch():
    component = APP + '/.MainActivity'
    deadline = time.monotonic() + 40
    while time.monotonic() < deadline:
        launcher = shell('cmd', 'package', 'query-activities', '--brief', '-a',
                         'android.intent.action.MAIN', '-c', 'android.intent.category.LEANBACK_LAUNCHER', '-p', APP)
        if component in launcher:
            result = shell('am', 'start', '-W', '-n', component)
            if 'Status: ok' in result:
                return
        time.sleep(1)
    raise AssertionError('O usuário do Android não disponibilizou o app no lançador após iniciar')


def wait_editor_controls_hidden():
    deadline = time.monotonic() + 10
    while time.monotonic() < deadline:
        screen = texts()
        if screen and not screen & {'Desligar editor', 'Editar pelo celular ou computador'}:
            return
        time.sleep(.2)
    raise AssertionError('O botão de edição ainda aparece na TV')


def editor(reveal=False):
    if reveal:
        key('DPAD_CENTER')
        wait_text('Editar pelo celular ou computador')
    key('DPAD_CENTER')
    wait_text('Iniciar editor')
    key('DPAD_CENTER')
    screen = wait_text('Desligar editor')
    host = next(value.removeprefix('http://') for value in screen if re.fullmatch(r'http://[\d.]+:\d+', value))
    code = next(value[-6:] for value in screen if re.fullmatch(r'Código: \d{6}', value))
    return host, code


def request(method, path, payload=None, cookie=None, origin=None, host_header=None):
    address, port = host.split(':')
    headers = {
        'Host': host_header or host,
        'Origin': origin or 'http://' + host,
        'Connection': 'close',
    }
    if cookie:
        headers['Cookie'] = cookie
    body = b''
    if payload is not None:
        headers['Content-Type'] = 'application/json'
        body = json.dumps(payload).encode()
    if options.host_port:
        conn = http.client.HTTPConnection('127.0.0.1', options.host_port, timeout=8)
        try:
            conn.request(method, path, body, headers)
            response = conn.getresponse()
            return response.status, dict(response.getheaders()), response.read()
        finally:
            conn.close()

    headers['Content-Length'] = str(len(body))
    raw = (
        f'{method} {path} HTTP/1.1\r\n'
        + ''.join(f'{key}: {value}\r\n' for key, value in headers.items())
        + '\r\n'
    ).encode() + body
    answer = adb('shell', '-T', 'toybox', 'nc', '-w', '4', address, port, data=raw, timeout=10)
    head, body = answer.split(b'\r\n\r\n', 1)
    first, *lines = head.decode().split('\r\n')
    return int(first.split()[1]), dict(line.split(': ', 1) for line in lines), body


def redirect(add):
    if options.host_port:
        rule = f'tcp:{options.host_port}'
        adb('emu', 'redir', 'add' if add else 'del', rule + (':' + host.split(':')[1] if add else ''))


def expect(status, method, path, **kwargs):
    actual, headers, body = request(method, path, **kwargs)
    assert actual == status, (status, actual, body)
    return headers, body


def run():
    global host
    if options.check_offline:
        assert [name for _, name in socket.if_nameindex()] == ['lo'], 'O host de teste ainda tem interface externa'
    assert shell('getprop', 'ro.build.version.sdk') == '28'
    print('Android:', shell('getprop', 'ro.build.version.release'), shell('getprop', 'ro.build.characteristics'), flush=True)
    # Limpa exclusivamente este app no emulador de testes.
    assert shell('pm', 'clear', APP) == 'Success'
    launch()
    wait_text('Pão francês')
    key('DPAD_RIGHT')
    switched = time.monotonic()
    wait_text('Bolo de cenoura', seconds=4)
    time.sleep(max(0, switched + 5 - time.monotonic()))
    wait_text('Bolo de cenoura', seconds=2)
    wait_text('Café com pão na chapa', seconds=10)
    assert time.monotonic() - switched >= 7.5, 'A oferta avançou antes de oito segundos'
    print('Controle e rotação aprovados', flush=True)

    host, pin = editor()
    redirect(True)
    try:
        expect(200, 'GET', '/')
        expect(401, 'GET', '/api/board')
        expect(401, 'POST', '/api/board', payload={'revision': 0, 'offers': []})
        expect(403, 'POST', '/api/pair', payload={'code': pin}, origin='http://outro.test')
        expect(403, 'GET', '/', host_header='outro.test')
        wrong = '000001' if pin == '000000' else '000000'
        expect(401, 'POST', '/api/pair', payload={'code': wrong})
        headers, saved = expect(200, 'POST', '/api/pair', payload={'code': pin})
        assert 'HttpOnly' in headers['Set-Cookie'] and 'SameSite=Strict' in headers['Set-Cookie']
        cookie = headers['Set-Cookie'].split(';', 1)[0]
        board = json.loads(saved)
        assert {offer['name'] for offer in board['offers']} == NAMES
        assert all(offer['description'] == '' for offer in board['offers'])
        bread, cake, combo = board['offers']
        bread['priceCents'] = 450_000_00
        bread['description'] = '2 quartos, 64 m² e 1 vaga'
        bread['photo'] = PNG
        bread['template'] = 'custom'
        board['identity']['name'] = 'Padaria de teste'
        board['identity']['logo'] = PNG
        board['identity']['signature'] = 'Estúdio do bairro'
        board['identity']['accent'] = '#123'
        expect(422, 'POST', '/api/board', cookie=cookie, payload=board)
        board['identity']['accent'] = '#135e44'
        expect(422, 'POST', '/api/board', cookie=cookie, payload=board)
        bread['artwork'] = PNG
        expect(422, 'POST', '/api/board', cookie=cookie, payload=board)
        bread['artwork'] = ART_16_9
        description = bread['description']
        bread['description'] = 'a' * 121
        expect(422, 'POST', '/api/board', cookie=cookie, payload=board)
        bread['description'] = description
        cake['enabled'] = False
        combo['expiresOn'] = '2000-01-01'
        board['offers'] = [cake, bread, combo]
        _, saved = expect(200, 'POST', '/api/board', cookie=cookie, payload=board)
        screen = wait_text('R$ 450.000,00', seconds=9)
        assert 'Pão francês' in screen and not screen & (NAMES - {'Pão francês'})
        assert description in screen
        assert screen & {'1 / 1'}
        wait_text('Estúdio do bairro')
        saved = json.loads(saved)
        assert saved['offers'][1]['photo']
        assert base64.b64decode(saved['offers'][1]['artwork']).startswith(b'\xff\xd8')
        assert saved['identity']['signature'] == 'Estúdio do bairro'
        assert saved['identity']['accent'] == '#135E44'
        assert saved['identity']['logo']
        assert saved['identity']['name'] == 'Padaria de teste'
        assert base64.b64decode(saved['offers'][1]['photo']).startswith(b'\xff\xd8')
        expect(422, 'POST', '/api/board', cookie=cookie, payload={
            'revision': saved['revision'], 'offers': [{**bread, 'photo': 'bm90IGFuIGltYWdl'}],
        })
        expect(422, 'POST', '/api/board', cookie=cookie, payload=board)
        print('Pareamento, validação, foto, ordenação e atualização sem controle aprovados', flush=True)
    finally:
        key('DPAD_CENTER')
        wait_editor_controls_hidden()
        try:
            request('GET', '/')
        except (OSError, ValueError, subprocess.CalledProcessError):
            pass
        else:
            raise AssertionError('Editor respondeu após ser desligado')
        finally:
            redirect(False)

    # Reinicia o Android e abre o último painel sem qualquer edição.
    previous_boot = shell('cat', '/proc/sys/kernel/random/boot_id')
    adb('reboot')
    deadline = time.monotonic() + 135
    while time.monotonic() < deadline:
        time.sleep(2)
        try:
            boot = shell('cat', '/proc/sys/kernel/random/boot_id')
            if boot and boot != previous_boot and shell('getprop', 'sys.boot_completed') == '1':
                if shell('pm', 'path', APP).startswith('package:'):
                    break
        except subprocess.CalledProcessError:
            continue
    else:
        raise AssertionError('Android e o gerenciador de pacotes não terminaram de reiniciar')
    launch()
    assert 'Pão francês' in wait_text('R$ 450.000,00', seconds=24)
    wait_text('2 quartos, 64 m² e 1 vaga')
    wait_text('Estúdio do bairro')
    wait_text('Padaria de teste')
    wait_editor_controls_hidden()
    print('Persistência depois de reiniciar aprovada', flush=True)
    if options.check_offline:
        print('Painel e editor testados sem saída para a Internet', flush=True)

    host, pin = editor(reveal=True)
    redirect(True)
    try:
        wrong = '000001' if pin == '000000' else '000000'
        for _ in range(7):
            expect(401, 'POST', '/api/pair', payload={'code': wrong})
        expect(429, 'POST', '/api/pair', payload={'code': wrong})
        expect(429, 'POST', '/api/pair', payload={'code': pin})
    finally:
        key('DPAD_CENTER')
        wait_editor_controls_hidden()
        redirect(False)
    host, pin = editor(reveal=True)
    redirect(True)
    try:
        headers, data = expect(200, 'POST', '/api/pair', payload={'code': pin})
        cookie = headers['Set-Cookie'].split(';', 1)[0]
        board = json.loads(data)
        assert board['identity'] == saved['identity']
        board['offers'][1]['expiresOn'] = '2000-01-01'
        expect(200, 'POST', '/api/board', cookie=cookie, payload=board)
        neutral = wait_text('Ofertas em breve')
        assert not any(price.startswith('R$') for price in neutral), neutral
        assert '2 quartos, 64 m² e 1 vaga' not in neutral
        print('Limite de tentativas, validade e painel neutro aprovados', flush=True)
    finally:
        key('DPAD_CENTER')
        wait_editor_controls_hidden()
        redirect(False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--adb', default='adb')
    parser.add_argument('--serial', default='emulator-5556')
    parser.add_argument('--host-port', type=int, help='Porta local opcional para redirecionamento do emulador')
    parser.add_argument('--check-offline', action='store_true', help='Confere que o emulador e o teste estão numa rede sem saída externa')
    parser.add_argument('--probe', action='store_true', help='Usa o leitor de tela de teste se instalado')
    options = parser.parse_args()
    if not options.serial.startswith('emulator-'):
        parser.error('Use um emulador descartável')
    run()
