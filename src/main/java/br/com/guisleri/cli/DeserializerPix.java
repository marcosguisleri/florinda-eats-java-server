package br.com.guisleri.cli;

import br.com.guisleri.domain.Pix;

import java.io.*;

public class DeserializerPix {

    void main() throws Exception {
        
        try (var fis = new FileInputStream("pix.ser");
             var ois = new ObjectInputStream(fis)) {
            Pix pix = (Pix) ois.readObject();
            IO.println(pix);
        }
        
    }

}
