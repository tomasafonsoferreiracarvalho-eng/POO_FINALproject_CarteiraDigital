//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================
package carteiradigital.controller;

import carteiradigital.model.blockchain.BlockChain;
import carteiradigital.model.wallet.User;
import carteiradigital.model.wallet.Wallet;

import java.io.*;
import java.util.ArrayList;

/**
 * Controlador principal da aplicação — o "cérebro" do sistema.
 *
 * Gere o ciclo de vida da sessão do utilizador (login, registo, logout), a
 * blockchain partilhada e a lista de todas as carteiras persistidas em disco.
 *
 *
 * É o ponto de entrada para todos os outros controllers. Usa injeção de
 * dependência — os outros controllers recebem este AppController no construtor,
 * em vez de criarem um novo, para não perderem o estado da sessão.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class AppController {

    /**
     * Utilizador com sessão atualmente ativa (null se não há sessão).
     */
    private User currentUser;

    /**
     * A blockchain partilhada por todos os utilizadores.
     */
    private BlockChain blockchain;

    /**
     * Lista de todas as carteiras de todos os utilizadores.
     */
    private ArrayList<Wallet> wallets;

    /**
     * Caminho do ficheiro onde as carteiras são persistidas, resolvido
     * automaticamente via {@link User#resolveKeyPath(String)} para funcionar
     * tanto no NetBeans como ao correr o .jar diretamente.
     */
    private static final String WALLETS_FILE = User.resolveKeyPath("wallets.dat");

    /**
     * Inicializa o controlador principal. Cria a blockchain e carrega as
     * carteiras do ficheiro wallets.dat. Se o ficheiro não existir, começa com
     * lista de carteiras vazia.
     */
    public AppController() {
        this.blockchain = new BlockChain();
        loadWallets();
    }

    /**
     * Carrega a lista de carteiras do ficheiro wallets.dat. O Java deserializa
     * automaticamente os objetos do ficheiro binário. Se o ficheiro não
     * existir, inicializa uma lista vazia.
     */
    private void loadWallets() {
        try {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(WALLETS_FILE));
            this.wallets = (ArrayList<Wallet>) in.readObject();
            in.close();
        } catch (Exception e) {
            this.wallets = new ArrayList<>();
        }
    }

    /**
     * Persiste a lista de carteiras no ficheiro wallets.dat. O Java serializa
     * os objetos diretamente para bytes — não é necessário escrever código de
     * parsing, o Java trata de tudo automaticamente.
     *
     * @throws IOException se não for possível escrever no ficheiro
     */
    public void saveWallets() throws IOException {
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(WALLETS_FILE));
        out.writeObject(wallets);
        out.close();
    }

    /**
     * Tenta autenticar um utilizador com nome e password. Carrega as chaves RSA
     * do utilizador dos ficheiros .priv e .pub.
     *
     * @param username nome do utilizador
     * @param password password do utilizador
     * @return true se o login foi bem sucedido, false se as credenciais estão
     * erradas
     */
    public boolean login(String username, String password) {
        try {
            this.currentUser = new User(username, password);
            return true;
        } catch (Exception e) {
            this.currentUser = null;
            return false;
        }
    }

    /**
     * Regista um novo utilizador gerando o seu par de chaves RSA. As chaves são
     * guardadas em ficheiros .priv e .pub na pasta do projeto.
     *
     * @param name nome do novo utilizador
     * @param password password para encriptar a chave privada
     * @throws Exception se o registo falhar (ex: utilizador já existe)
     */
    public void register(String name, String password) throws Exception {
        User.register(name, password);
    }

    /**
     * Termina a sessão do utilizador atual. O currentUser fica null até ao
     * próximo login.
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Devolve o utilizador com sessão atualmente ativa.
     *
     * @return utilizador logado, ou null se não há sessão
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Devolve a blockchain do sistema.
     *
     * @return a blockchain partilhada
     */
    public BlockChain getBlockchain() {
        return blockchain;
    }

    /**
     * Devolve a lista de todas as carteiras do sistema.
     *
     * @return lista de carteiras de todos os utilizadores
     */
    public ArrayList<Wallet> getWallets() {
        return wallets;
    }

    /**
     * Verifica se existe uma sessão ativa.
     *
     * @return true se há um utilizador logado, false caso contrário
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
