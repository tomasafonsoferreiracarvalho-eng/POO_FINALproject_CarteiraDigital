//=============================================================================
//::     Antonio Manuel Rodrigues Manso                                      ::
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R      ::
//::     Escola Superior de Tecnologia de Tomar                              ::
//::     e-mail: manso@ipt.pt                                                ::
//::     url   : http://orion.ipt.pt/~manso                                  ::
//::     This software was build with the purpose of investigate and         ::
//::     learning.                                                           ::
//::     Some things were changed by the students:                           ::
//::     Pedro Lopes Nº27228 and Tomás Carvalho Nº28175.                     ::
//::                                                               (c)2026   ::
//=============================================================================
package carteiradigital.model.wallet;

import carteiradigital.helpers.Security;
import java.io.File;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.HexFormat;

/**
 * Representa um utilizador autenticado no sistema.
 *
 * Carrega o par de chaves RSA do utilizador a partir dos ficheiros .priv e
 * .pub. A localização destes ficheiros é resolvida automaticamente pelo método
 * {@link #resolveKeyPath(String)}, que tenta encontrá-los em dois locais por
 * ordem de prioridade:
 *
 * Na pasta onde o .jar está localizado (produção). Na pasta raiz do projeto,
 * subindo um nível a partir de {@code build/classes/} (ambiente NetBeans).
 *
 * Esta estratégia garante que o login funciona tanto ao correr o .jar
 * diretamente como ao correr dentro do NetBeans, sem necessidade de alterar
 * nenhuma configuração.
 *
 * @author Antonio Manuel Rodrigues Manso
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.1
 */
public class User {

    private final String name;
    private final PublicKey pub;
    private final PrivateKey priv;

    /**
     * Carrega o utilizador a partir dos seus ficheiros de chaves. O caminho dos
     * ficheiros é resolvido automaticamente via
     * {@link #resolveKeyPath(String)}.
     *
     * @param name nome do utilizador (corresponde ao nome base dos ficheiros
     * .priv e .pub)
     * @param password password usada para desencriptar a chave privada
     */
    public User(String name, String password) {
        this.name = name;
        this.priv = Security.loadPrivateKey(resolveKeyPath(name + ".priv"), password.toCharArray());
        this.pub = Security.loadPublicKey(resolveKeyPath(name + ".pub"));
        System.out.println(name + " loaded.");
    }

    /**
     * Regista um novo utilizador gerando o seu par de chaves RSA e guardando-as
     * em disco. O caminho de destino é resolvido automaticamente via
     * {@link #resolveKeyPath(String)}.
     *
     * @param name nome do novo utilizador
     * @param password password para encriptar a chave privada
     */
    public static void register(String name, String password) {
        KeyPair kp = Security.generateKeyPair();
        Security.savePrivateKey(kp.getPrivate(), resolveKeyPath(name + ".priv"), password.toCharArray());
        Security.savePublicKey(kp.getPublic(), resolveKeyPath(name + ".pub"));
        System.out.println(name + " registered.");
    }

    /**
     * Resolve o caminho completo de um ficheiro de chaves (.priv ou .pub),
     * tentando localizá-lo em dois sítios por ordem de prioridade:
     *
     *
     * Pasta do .jar quando a aplicação corre como executável distribuído. O
     * código fonte é um ficheiro .jar, por isso sobe-se um nível a partir da
     * localização da classe para obter a pasta {@code dist/}. Raiz do projeto
     * (NetBeans)durante o desenvolvimento, o NetBeans compila as classes para
     * {@code build/classes/}. Subindo dois níveis chega-se à raiz do projeto
     * onde os ficheiros .priv e .pub residem.
     *
     *
     * Se nenhum dos dois caminhos encontrar o ficheiro, devolve o nome simples
     * (comportamento original), deixando o Java usar o working directory como
     * fallback.
     *
     * @param filename nome do ficheiro a localizar (ex: {@code "jonh.priv"})
     * @return caminho absoluto do ficheiro se encontrado numa das pastas
     * conhecidas, ou {@code filename} sem caminho como fallback
     */
    public static String resolveKeyPath(String filename) {
        try {
            File codeLocation = new File(User.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());

            File candidate1 = new File(codeLocation.getParent(), filename);

            File candidate2 = new File(codeLocation.getParentFile().getParent(), filename);

            File candidate3 = new File(codeLocation.getParentFile().getParentFile().getParent(), filename);

            if (candidate1.exists()) {
                return candidate1.getAbsolutePath();
            }
            if (candidate2.exists()) {
                return candidate2.getAbsolutePath();
            }
            if (candidate3.exists()) {
                return candidate3.getAbsolutePath();
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
        return filename;
    }

    /**
     * Devolve uma representação textual do utilizador com o nome e as chaves
     * pública e privada em formato hexadecimal.
     *
     * @return string com nome e chaves do utilizador
     */
    @Override
    public String toString() {
        return "User : " + name
                + "\nPublic Key  : " + HexFormat.of().formatHex(pub.getEncoded())
                + "\nPrivate Key : " + HexFormat.of().formatHex(priv.getEncoded());
    }

    /**
     * Devolve o nome do utilizador.
     *
     * @return nome do utilizador
     */
    public String getName() {
        return name;
    }

    /**
     * Devolve a chave pública do utilizador.
     *
     * @return chave pública EC
     */
    public PublicKey getPub() {
        return pub;
    }

    /**
     * Devolve a chave privada do utilizador.
     *
     * @return chave privada EC
     */
    public PrivateKey getPriv() {
        return priv;
    }

    private static final long serialVersionUID = 202604241504L;
}
