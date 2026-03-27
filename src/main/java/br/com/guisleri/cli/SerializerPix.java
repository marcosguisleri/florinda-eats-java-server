package br.com.guisleri.cli;

import br.com.guisleri.domain.Pix;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.math.BigDecimal;
import java.time.Instant;

public class SerializadorPix {

    void main() throws Exception {

        Pix pix = new Pix(1L, new BigDecimal("4.935"), "gustavoguisleri20@gmail.com", Instant.now(), "Java");

        try (var fos = new FileOutputStream("pix.ser");
                    var oos=new ObjectOutputStream(fos)) {
            oos.writeObject(pix);
        }

    }

}
