'use strict';

const MAX_OFFERS = 12;
const MAX_PHOTO_BYTES = 230000;
const $ = id => document.getElementById(id);
let draft = [];
let revision = 0;
const DEFAULT_ACCENT = '#FFC274';
let identity = {name:'', logo:'', signature:'', accent:DEFAULT_ACCENT, background:''};

const TEMPLATES = [
  ['classic', 'Clássico · foto à direita'],
  ['showcase', 'Vitrine · foto à esquerda'],
  ['bold', 'Destaque · preço em faixa colorida'],
  ['custom', 'Meu modelo · arte própria em 16:9']
];
let busy = false;
let photosReading = 0;
let sessionAvailable = true;

function status(message = '', error = false) {
  $('status').textContent = message;
  $('status').hidden = !message;
  $('status').classList.toggle('error', error);
}

async function api(path, body) {
  const options = body === undefined ? {cache:'no-store'} : {
    method:'POST',
    headers:{'Content-Type':'application/json'},
    body:JSON.stringify(body)
  };
  let response;
  try {
    response = await fetch(path, options);
  } catch {
    throw new Error('A TV não respondeu. Confira o Wi-Fi e se o editor está aberto na TV.');
  }
  const result = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(result.error || 'O editor da TV não respondeu.');
  return result;
}

function element(tag, text) {
  const node = document.createElement(tag);
  if (text) node.textContent = text;
  return node;
}

function button(label, action) {
  const node = element('button', label);
  node.type = 'button';
  node.addEventListener('click', action);
  return node;
}

function field(label, attrs, value, change) {
  const wrap = element('label', label);
  const input = element('input');
  for (const [key, setting] of Object.entries(attrs)) input.setAttribute(key, setting);
  input.value = value;
  input.addEventListener('input', () => change(input.value));
  wrap.append(input);
  return wrap;
}

function applyBoard(board) {
  revision = board.revision;
  $('rotation-seconds').value = board.rotationSeconds ?? 8;
  identity = {name:'', logo:'', signature:'', accent:DEFAULT_ACCENT, background:'', ...board.identity};
  $('shop-name').value = identity.name;
  $('shop-signature').value = identity.signature;
  updateAccent(identity.accent);
  updateBackground(identity.background);
  renderLogo();
  draft = board.offers.map(item => ({
    ...item, description: item.description ?? '', price: (item.priceCents / 100).toFixed(2).replace('.', ',')
  }));
  if ($('board').hidden) {
    document.querySelector('.savebar').prepend($('status'));
    document.body.classList.add('editor-open');
    $('pair').hidden = true;
    $('board').hidden = false;
    setTimeout(checkSession, 3000);
  }
  render();
}

async function checkSession() {
  if (!document.hidden) {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 2500);
    const banner = $('session-status');
    try {
      const response = await fetch('/api/session', {cache:'no-store', signal:controller.signal});
      sessionAvailable = response.ok;
      banner.textContent = response.status === 401
        ? 'A sessão expirou. Desligue e reabra o editor na TV para conectar de novo.'
        : 'Editor indisponível. Para voltar a editar, confira o endereço na TV.';
    } catch {
      sessionAvailable = false;
      banner.textContent = 'Editor indisponível. Para voltar a editar, confira o endereço na TV.';
    } finally {
      clearTimeout(timeout);
    }
    banner.hidden = sessionAvailable;
    updateControls();
  }
  setTimeout(checkSession, 3000);
}

function offerImage(offer, property, label, previewLabel) {
  const container = element('div');
  container.className = 'photo';
  const upload = element('label', label);
  const input = element('input');
  input.type = 'file';
  input.accept = 'image/jpeg,image/png';
  const artwork = property === 'artwork';
  input.addEventListener('change', async () => {
    const file = input.files[0];
    if (!file) return;
    photosReading++;
    updateControls();
    try {
      const normalized = await shrinkPhoto(file, property);
      if (draft.includes(offer)) offer[property] = normalized;
      status();
    } catch (error) {
      status(error.message, true);
    } finally {
      photosReading--;
      render();
    }
  });
  upload.append(input);
  container.append(upload);
  if (artwork) container.append(element('small', 'Envie um PNG ou JPEG horizontal em 16:9, como 1280 × 720 ou 1920 × 1080. O editor ajusta o tamanho. Deixe espaço para o nome e o preço à esquerda.'));
  if (offer[property]) {
    const preview = element('img');
    preview.alt = previewLabel;
    preview.src = 'data:image/jpeg;base64,' + offer[property];
    if (artwork) preview.className = 'artwork-preview';
    container.append(preview, button(artwork ? 'Remover arte' : 'Remover foto', () => {
      offer[property] = '';
      render();
    }));
  }
  return container;
}

function render() {
  const list = $('list');
  list.replaceChildren();
  if (!draft.length) list.append(element('p', 'Adicione uma oferta para exibir na TV.'));
  for (const [index, offer] of draft.entries()) {
    const panel = element('article');
    const top = element('div');
    top.className = 'offer-head';
    const enabled = element('label', 'Ativa');
    enabled.className = 'inline';
    const toggle = element('input');
    toggle.type = 'checkbox';
    toggle.checked = offer.enabled;
    toggle.addEventListener('change', () => { offer.enabled = toggle.checked; });
    enabled.prepend(toggle);
    top.append(element('strong', 'Oferta ' + (index + 1)), enabled);
    panel.append(top);

    const fields = element('div');
    fields.className = 'fields';
    fields.append(
      field('Nome', {maxlength:'80', required:''}, offer.name, text => { offer.name = text; }),
      field('Descrição (opcional)', {maxlength:'120', placeholder:'Ex.: 2 quartos, 64 m² e 1 vaga'}, offer.description,
        text => { offer.description = text; }),
      field('Preço em R$', {inputmode:'decimal', maxlength:'12', required:'', placeholder:'12,90'}, offer.price, text => { offer.price = text; }),
      field('Validade (opcional)', {type:'date', min:'2000-01-01', max:'2100-12-31'}, offer.expiresOn, text => { offer.expiresOn = text; })
    );
    panel.append(fields);

    const templateField = element('label', 'Modelo na TV');
    templateField.className = 'template-field';
    const templates = element('select');
    for (const [value, label] of TEMPLATES) {
      const option = element('option', label);
      option.value = value;
      templates.append(option);
    }
    templates.value = offer.template || 'classic';
    const artwork = offerImage(offer, 'artwork', 'Arte de fundo', 'Prévia da arte');
    artwork.hidden = templates.value !== 'custom';
    templates.addEventListener('change', () => {
      offer.template = templates.value;
      artwork.hidden = templates.value !== 'custom';
    });
    templateField.append(templates);
    panel.append(templateField, artwork, offerImage(offer, 'photo', 'Foto (opcional, JPEG ou PNG)', 'Prévia da foto'));

    const actions = element('div');
    actions.className = 'offer-actions';
    const up = button('Subir', () => move(index, -1));
    up.disabled = index === 0;
    up.setAttribute('aria-label', 'Subir oferta ' + (index + 1));
    const down = button('Descer', () => move(index, 1));
    down.disabled = index === draft.length - 1;
    down.setAttribute('aria-label', 'Descer oferta ' + (index + 1));
    actions.append(up, down, button('Excluir', () => { draft.splice(index, 1); render(); }));
    panel.append(actions);
    list.append(panel);
  }
  updateControls();
}

function move(index, direction) {
  const other = index + direction;
  if (other < 0 || other >= draft.length) return;
  [draft[index], draft[other]] = [draft[other], draft[index]];
  render();
}

function updateControls() {
  $('editable').disabled = busy;
  $('identity').disabled = busy;
  $('display-settings').disabled = busy;
  $('save').disabled = !sessionAvailable || busy || photosReading > 0;
  $('add').disabled = busy || draft.length >= MAX_OFFERS;
}

function valueInCents(input) {
  let value = input.trim();
  if (/^[0-9]{1,3}(?:\.[0-9]{3}){1,2}(?:,[0-9]{1,2})?$/.test(value)) value = value.replace(/\./g, '');
  if (!/^[0-9]{1,7}(?:[.,][0-9]{1,2})?$/.test(value)) return 0;
  const [whole, fraction = ''] = value.replace(',', '.').split('.');
  return Number(whole) * 100 + Number((fraction + '00').slice(0, 2));
}

async function shrinkPhoto(file, kind = 'photo') {
  const logo = kind === 'logo';
  const artwork = kind === 'artwork';
  if (!['image/jpeg','image/png'].includes(file.type) || file.size > 8_000_000) {
    throw new Error('Escolha uma foto JPEG ou PNG de até 8 MB.');
  }
  const url = URL.createObjectURL(file);
  try {
    const image = new Image();
    image.src = url;
    await image.decode();
    if (!image.naturalWidth || !image.naturalHeight || image.naturalWidth * image.naturalHeight > 35_000_000) {
      throw new Error('A foto é grande demais. Use outra imagem.');
    }
    if (artwork) return await readImageBase64(await resizeArtwork(image));
    const maxSide = logo ? 384 : 1120;
    const scale = Math.min(1, maxSide / Math.max(image.naturalWidth, image.naturalHeight));
    const canvas = document.createElement('canvas');
    canvas.width = Math.max(1, Math.round(image.naturalWidth * scale));
    canvas.height = Math.max(1, Math.round(image.naturalHeight * scale));
    const context = canvas.getContext('2d');
    if (!logo) {
      context.fillStyle = '#ffffff';
      context.fillRect(0, 0, canvas.width, canvas.height);
    }
    context.drawImage(image,0,0,canvas.width,canvas.height);
    const attempts = logo ? [1, .8, .6, .45, .32] : [.82, .7, .58, .45, .3];
    const {width, height} = canvas;
    for (const value of attempts) {
      if (logo) {
        canvas.width = Math.max(1, Math.round(width * value));
        canvas.height = Math.max(1, Math.round(height * value));
        context.drawImage(image, 0, 0, canvas.width, canvas.height);
      }
      const blob = await new Promise(resolve => canvas.toBlob(resolve, logo ? 'image/png' : 'image/jpeg', value));
      if (blob && blob.size <= (logo ? 150000 : MAX_PHOTO_BYTES)) return await readImageBase64(blob);
    }
    throw new Error('Não foi possível reduzir a foto o suficiente.');
  } finally {
    URL.revokeObjectURL(url);
  }
}

async function resizeArtwork(image) {
  const width = image.naturalWidth;
  const height = image.naturalHeight;
  const expectedWidth = height * 16 / 9;
  if (Math.abs(width - expectedWidth) > expectedWidth * .01) {
    throw new Error('A arte tem ' + width + ' × ' + height + ' pixels. Use 16:9, como 1280 × 720 ou 1920 × 1080.');
  }
  const cropWidth = Math.min(width, expectedWidth);
  const cropHeight = Math.min(height, width * 9 / 16);
  const left = (width - cropWidth) / 2;
  const top = (height - cropHeight) / 2;
  const originalUnits = Math.max(1, Math.floor(cropWidth / 16));
  const canvas = document.createElement('canvas');
  const context = canvas.getContext('2d');
  for (const maxUnits of [80, 60, 45]) {
    const units = Math.min(originalUnits, maxUnits);
    canvas.width = 16 * units;
    canvas.height = 9 * units;
    context.fillStyle = '#ffffff';
    context.fillRect(0, 0, canvas.width, canvas.height);
    context.drawImage(image, left, top, cropWidth, cropHeight, 0, 0, canvas.width, canvas.height);
    for (const quality of [.82, .7, .58, .45]) {
      const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/jpeg', quality));
      if (blob && blob.size <= 135000) return blob;
    }
  }
  throw new Error('Não foi possível reduzir a arte. Tente exportar em JPEG a 1280 × 720.');
}

function readImageBase64(blob) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result.split(',')[1]);
    reader.onerror = reject;
    reader.readAsDataURL(blob);
  });
}

function renderLogo() {
  const preview = $('shop-logo-preview');
  if (identity.logo) preview.src = 'data:image/png;base64,' + identity.logo;
  else preview.removeAttribute('src');
  preview.hidden = !identity.logo;
  $('remove-logo').hidden = !identity.logo;
}

function updateAccent(value) {
  identity.accent = value.toUpperCase();
  $('shop-accent').value = value.toLowerCase();
  $('accent-value').textContent = identity.accent;
}

function updateBackground(value) {
  identity.background = value.toUpperCase();
  $('shop-background').value = value ? value.toLowerCase() : '#181613';
  $('background-value').textContent = identity.background || 'Do modelo';
}

$('shop-background').addEventListener('input', event => updateBackground(event.target.value));
$('reset-background').addEventListener('click', () => updateBackground(''));
$('shop-accent').addEventListener('input', event => updateAccent(event.target.value));
$('reset-accent').addEventListener('click', () => updateAccent(DEFAULT_ACCENT));
$('shop-signature').addEventListener('input', () => { identity.signature = $('shop-signature').value; });
$('shop-name').addEventListener('input', () => { identity.name = $('shop-name').value; });
$('shop-logo').addEventListener('change', async () => {
  const file = $('shop-logo').files[0];
  if (!file) return;
  photosReading++;
  $('shop-logo').disabled = true;
  $('remove-logo').disabled = true;
  updateControls();
  try {
    identity.logo = await shrinkPhoto(file, 'logo');
    renderLogo();
    status();
  } catch (error) {
    status(error.message, true);
  } finally {
    $('shop-logo').value = '';
    $('shop-logo').disabled = false;
    $('remove-logo').disabled = false;
    photosReading--;
    updateControls();
  }
});
$('remove-logo').addEventListener('click', () => {
  identity.logo = '';
  renderLogo();
});

$('pair-form').addEventListener('submit', async event => {
  event.preventDefault();
  $('pair-button').disabled = true;
  status('Conectando…');
  try {
    applyBoard(await api('/api/pair', {code:$('code').value}));
    $('code').value = '';
    status('Dispositivo conectado à TV.');
  } catch (error) {
    status(error.message, true);
  } finally {
    $('pair-button').disabled = false;
  }
});

$('add').addEventListener('click', () => {
  if (draft.length >= MAX_OFFERS) return;
  draft.push({id:'',name:'',description:'',price:'',enabled:true,expiresOn:'',photo:'',template:'classic',artwork:''});
  render();
  const name = $('list').lastElementChild.querySelector('input[required]');
  if (name) name.focus();
});

$('save').addEventListener('click', async () => {
  if (busy || photosReading) return;
  const rotation = $('rotation-seconds');
  if (!rotation.checkValidity()) {
    status('Escolha um tempo inteiro entre 3 e 60 segundos.', true);
    rotation.focus();
    return;
  }
  const offers = [];
  for (const [index, offer] of draft.entries()) {
    const priceCents = valueInCents(offer.price);
    const name = offer.name.trim();
    if (!name || !priceCents || priceCents > 999999999) {
      status('Oferta ' + (index + 1) + ': confira o nome e o preço.', true);
      return;
    }
    if (offer.template === 'custom' && !offer.artwork) {
      status('Oferta ' + (index + 1) + ': escolha a arte de fundo para Meu modelo.', true);
      return;
    }
    offers.push({
      id:offer.id, name, description:offer.description.trim(), priceCents, enabled:offer.enabled,
      expiresOn:offer.expiresOn, photo:offer.photo, template:offer.template || 'classic', artwork:offer.artwork || ''
    });
  }
  busy = true;
  updateControls();
  status('Salvando na TV…');
  try {
    applyBoard(await api('/api/board', {revision, offers, identity, rotationSeconds: rotation.valueAsNumber}));
    status('Ofertas salvas. A TV já foi atualizada.');
  } catch (error) {
    status(error.message,true);
  } finally {
    busy = false;
    updateControls();
  }
});

api('/api/board').then(applyBoard).catch(() => {});
