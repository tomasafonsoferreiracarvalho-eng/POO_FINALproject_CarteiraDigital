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

import carteiradigital.helpers.Utils;

import carteiradigital.model.wallet.Transaction;

import java.io.IOException;
import java.util.ArrayList;

public class BlockChain {

    /**
     * Caminho do ficheiro onde a blockchain é persistida, resolvido
     * automaticamente via
     * {@link carteiradigital.model.wallet.User#resolveKeyPath(String)} para
     * funcionar tanto no NetBeans como ao correr o .jar diretamente.
     */
    private static final String fileName = carteiradigital.model.wallet.User.resolveKeyPath("Blockchain.clk");

    //list of blocks
    private ArrayList<Block> chain;

    public BlockChain() {
        try {
            //try to load chain
            chain = Utils.load(fileName);
        } catch (Exception e) {
            //init new chain
            chain = new ArrayList<>();
            //creates first block
            Block genesis = new Block("000000000000", "genesis block");
            chain.add(genesis);
        }

    }

    public ArrayList<Block> getChain() {
        return chain;
    }

    //vai usar sempre a pass "123qwe" como no bloco genesis
    public void add(String data) {
        try {
            chain.add(new BlockPOS(this, data, "123qwe"));
            Utils.save(chain, fileName);
        } catch (IOException ex) {
            System.getLogger(BlockChain.class.getName())
                    .log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public double getBalance(String user) {
        double balance = 0;
        for (int i = 1; i < chain.size(); i++) {
            //:::::::::::::::::::::::::::::::::::::::::::::::::::::::
            //try to extract transactions from data
            //:::::::::::::::::::::::::::::::::::::::::::::::::::::::
            try {
                Transaction t = Utils.fromBase64(chain.get(i).getData());
                //update balance
                if (t.getDestination().equalsIgnoreCase(user)) {
                    balance += t.getValue();
                }
                if (t.getSource().equalsIgnoreCase(user)) {
                    balance -= t.getValue();
                }
            } catch (Exception e) {
                //not  base64 - do nothing
            }
        }
        return balance;
    }

    @Override
    public String toString() {
        String txt = "";
        for (Block block : chain) {
            txt += block.toString() + "\n";
        }
        return txt;
    }
    private static final long serialVersionUID = 202604240825L;
    
}
