package br.com.cafecomdadosegatos.tvdeofertas;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.Objects;

final class Offer {
    final String id;
    final String name;
    final String description;
    final int priceCents;
    final boolean enabled;
    final LocalDate expiresOn;
    final String photo;
    final String template;
    final String artwork;

    Offer(String id, String name, String description, int priceCents, boolean enabled,
          LocalDate expiresOn, String photo, String template, String artwork) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.priceCents = priceCents;
        this.enabled = enabled;
        this.expiresOn = expiresOn;
        this.photo = photo;
        this.template = template;
        this.artwork = artwork;
    }

    boolean activeOn(LocalDate day) {
        return enabled && (expiresOn == null || !day.isAfter(expiresOn));
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put("id", id).put("name", name).put("description", description)
                .put("priceCents", priceCents)
                .put("enabled", enabled).put("expiresOn", expiresOn == null ? "" : expiresOn.toString())
                .put("photo", photo == null ? "" : photo).put("template", template).put("artwork", artwork);
    }

    boolean sameContent(Offer other) {
        return other != null && name.equals(other.name) && description.equals(other.description)
                && priceCents == other.priceCents
                && enabled == other.enabled && Objects.equals(expiresOn, other.expiresOn)
                && Objects.equals(photo, other.photo) && template.equals(other.template) && artwork.equals(other.artwork);
    }
}
