package edu.fje.daw2.exercicis.ex13fitxers;

import java.util.Arrays;
import java.util.Optional;

/**
 * Tipus acceptats. Es reconeixen pels primers bytes del contingut:
 * el nom i el Content-Type els envia el client i es poden falsificar.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public enum TipusFitxer {

    PDF("application/pdf", new byte[]{'%', 'P', 'D', 'F', '-'}),
    PNG("image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'}),
    JPEG("image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    private final String mime;
    private final byte[] inici;

    TipusFitxer(String mime, byte[] inici) {
        this.mime = mime;
        this.inici = inici;
    }

    public String getMime() {
        return mime;
    }

    public static Optional<TipusFitxer> detectar(byte[] contingut) {
        return Arrays.stream(values())
                .filter(t -> contingut.length >= t.inici.length
                        && Arrays.equals(contingut, 0, t.inici.length, t.inici, 0, t.inici.length))
                .findFirst();
    }
}
