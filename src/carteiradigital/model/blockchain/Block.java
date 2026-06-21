//:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
//::                                                                         ::
//::     Antonio Manuel Rodrigues Manso                                      ::
//::                                                                         ::
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R        ::
//::     Escola Superior de Tecnologia de Tomar                              ::
//::     e-mail: manso@ipt.pt                                                ::
//::     url   : http://orion.ipt.pt/~manso                                  ::
//::                                                                         ::
//::     This software was build with the purpose of investigate and         ::
//::     learning.                                                           ::
//::     Some things were changed by the students:                           ::
//::     Pedro Lopes Nº27228 and Tomás Carvalho Nº28175.                     ::
//::                                                                         ::
//::                                                               (c)2026   ::
//:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
 //////////////////////////////////////////////////////////////////////////////

package carteiradigital.model.blockchain;

import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Block implements Serializable {

    //previous hash b64
    protected String prevHash;
    //data in base64
    protected String data;

    protected String myHash;  // 000000xxxxx

    public Block(String prevHash, String data) {
        this.prevHash = prevHash;
        this.data = data;

        try {

            String totalData = prevHash + data;

            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(totalData.getBytes());

            this.myHash = HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException ex) {
            System.getLogger(Block.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public boolean isValid() {
        try {

            String totalData = prevHash + data;

            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(totalData.getBytes());

            String blockHash = HexFormat.of().formatHex(hash);

            return blockHash.equals(myHash);

        } catch (NoSuchAlgorithmException ex) {

            System.getLogger(Block.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);

            return false;
        }
    }

    public String getPrevHash() {
        return prevHash;
    }

    public String getData() {
        return data;
    }

    public String getMyHash() {
        return myHash;
    }

    public String toString() {
        return prevHash
                + "[" + data + "] = "
                + myHash
                + "\t[" + isValid() + "]";
    }
    private static final long serialVersionUID = 202604240822L;

}
