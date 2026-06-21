//=============================================================================
//::     Pedro Lopes — Nº27228
//::     Tomás Carvalho — Nº28175
//::     I N S T I T U T O    P O L I T E C N I C O   D E   T O M A R
//::     Escola Superior de Tecnologia de Tomar
//::     (c) 2026
//=============================================================================

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package carteiradigital.view;

import carteiradigital.controller.AppController;
import carteiradigital.controller.TransactionController;
import carteiradigital.controller.WalletController;

/**
 * Janela principal da aplicação Carteira Digital.
 *
 * Gere a navegação entre os diferentes painéis usando substituição de
 * contentPane. Contém a barra de menus com acesso a todas as funcionalidades do
 * sistema.
 *
 *
 * @author Pedro Lopes — Nº27228
 * @author Tomás Carvalho — Nº28175
 * @version 1.0
 */
public class MainFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());
    private final AppController appController;
    private final WalletController walletController;

    /**
     * Navega para o painel Dashboard com os dados do utilizador logado.
     */
    public void showDashboard() {
        setContentPane(new DashboardPanel(this, appController, walletController));
        setJMenuBar(jMenuBar1);
        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de Login, escondendo a barra de menus. Chamado
     * quando o utilizador faz logout.
     */
    public void showLoginPanel() {
        setContentPane(new LoginPanel(this, appController));
        setJMenuBar(null);
        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de gestão de Carteiras.
     */
    public void showWalletPanel() {

        setContentPane(new WalletPanel(walletController, this));

        setJMenuBar(jMenuBar1);

        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de Transações.
     */
    public void showTransactionPanel() {

        setContentPane(new TransactionPanel(this, appController));

        setJMenuBar(jMenuBar1);

        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de visualização da Blockchain.
     */
    public void showBlockchainPanel() {

        setContentPane(new BlockchainPanel(this, appController));

        setJMenuBar(jMenuBar1);

        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de Histórico de Movimentos.
     */
    public void showMovimentosPanel() {
        setContentPane(new MovimentosPanel(this, appController));
        setJMenuBar(jMenuBar1);
        revalidate();
        repaint();
    }

    /**
     * Navega para o painel de Conversão de Criptomoedas.
     */
    public void showConversaoPanel() {
        setContentPane(new ConversaoPanel(this, appController));
        setJMenuBar(jMenuBar1);
        revalidate();
        repaint();
    }

    /**
     * x
     * Creates new form MainFrame
     */
    public MainFrame() {
        javax.swing.JOptionPane.setDefaultLocale(new java.util.Locale("pt", "PT"));
        this.appController = new AppController();
        this.walletController = new WalletController(appController);

        initComponents();

        try {
            setIconImage(new javax.swing.ImageIcon(getClass().getResource("/icone.png")).getImage());
        } catch (Exception e) {
            // ícone não encontrado, ignora
        }

        // Menu Ajuda → Sobre
        javax.swing.JMenuItem itemSobre = new javax.swing.JMenuItem("Sobre");
        itemSobre.addActionListener(e -> javax.swing.JOptionPane.showMessageDialog(this,
                "Carteira Digital v1.0\n"
                + "Pedro Lopes Nº27228\n"
                + "Tomás Carvalho Nº28175\n\n"
                + "Blockchain com consenso POS\n"
                + "IPT — POO 2025/2026",
                "Sobre", javax.swing.JOptionPane.INFORMATION_MESSAGE));
        jMenu5.add(itemSobre);
        javax.swing.JMenuItem itemConversao = new javax.swing.JMenuItem("Conversão de Criptos");
        itemConversao.addActionListener(e -> showConversaoPanel());
        jMenu2.add(itemConversao);

        // Menu Relatórios → CSV
        javax.swing.JMenuItem itemCsv = new javax.swing.JMenuItem("Exportar Transações (CSV)");
        itemCsv.addActionListener(e -> {
            if (!appController.isLoggedIn()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Faz login primeiro!");
                return;
            }
            try {
                TransactionController tc = new TransactionController(appController);
                carteiradigital.helpers.CsvExporter.export(tc.getTransactionOfCurrentOwner(), "transacoes.csv");
                javax.swing.JOptionPane.showMessageDialog(this, "Exportado para transacoes.csv!");
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        });
        menuHistoricoMovimentos.add(itemCsv);

// Menu Relatórios → JSON
        javax.swing.JMenuItem itemJson = new javax.swing.JMenuItem("Exportar Blockchain (JSON)");
        itemJson.addActionListener(e -> {
            try {
                carteiradigital.helpers.JsonExporter.export(appController.getBlockchain(), "blockchain.json");
                javax.swing.JOptionPane.showMessageDialog(this, "Exportado para blockchain.json!");
            } catch (Exception ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
            }
        });
        menuHistoricoMovimentos.add(itemJson);

        LoginPanel loginPanel = new LoginPanel(this, appController);
        setContentPane(loginPanel);
        setJMenuBar(null);
        setSize(700, 500);
        setMinimumSize(new java.awt.Dimension(700, 500));
        setPreferredSize(new java.awt.Dimension(900, 600));
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jPanel1 = new javax.swing.JPanel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        menuGerirCarteiras = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        menuNovaTransacao = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        menuVerBlockchain = new javax.swing.JMenuItem();
        menuHistoricoMovimentos = new javax.swing.JMenu();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenu5 = new javax.swing.JMenu();

        jMenuItem1.setText("jMenuItem1");

        jMenuItem2.setText("jMenuItem2");

        jMenuItem3.setText("jMenuItem3");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Carteira Digital");

        jPanel1.setBackground(new java.awt.Color(227, 242, 253));
        jPanel1.setForeground(new java.awt.Color(30, 30, 30));
        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);

        jMenuBar1.setBackground(new java.awt.Color(30, 30, 30));
        jMenuBar1.setForeground(new java.awt.Color(30, 30, 30));

        jMenu1.setBackground(new java.awt.Color(30, 30, 30));
        jMenu1.setForeground(new java.awt.Color(30, 30, 30));
        jMenu1.setText("Carteiras");

        menuGerirCarteiras.setText("Gerir Carteiras");
        menuGerirCarteiras.addActionListener(this::menuGerirCarteirasActionPerformed);
        jMenu1.add(menuGerirCarteiras);

        jMenuBar1.add(jMenu1);

        jMenu2.setBackground(new java.awt.Color(30, 30, 30));
        jMenu2.setForeground(new java.awt.Color(30, 30, 30));
        jMenu2.setText("Transações");

        menuNovaTransacao.setText("Nova Transação");
        menuNovaTransacao.addActionListener(this::menuNovaTransacaoActionPerformed);
        jMenu2.add(menuNovaTransacao);

        jMenuBar1.add(jMenu2);

        jMenu3.setBackground(new java.awt.Color(30, 30, 30));
        jMenu3.setForeground(new java.awt.Color(30, 30, 30));
        jMenu3.setText("Blockchain");

        menuVerBlockchain.setText("Ver Blockchain");
        menuVerBlockchain.addActionListener(this::menuVerBlockchainActionPerformed);
        jMenu3.add(menuVerBlockchain);

        jMenuBar1.add(jMenu3);

        menuHistoricoMovimentos.setBackground(new java.awt.Color(30, 30, 30));
        menuHistoricoMovimentos.setForeground(new java.awt.Color(30, 30, 30));
        menuHistoricoMovimentos.setText("Relatórios");

        jMenuItem4.setText("Histórico de Movimentos");
        jMenuItem4.addActionListener(this::jMenuItem4ActionPerformed);
        menuHistoricoMovimentos.add(jMenuItem4);

        jMenuBar1.add(menuHistoricoMovimentos);

        jMenu5.setBackground(new java.awt.Color(30, 30, 30));
        jMenu5.setForeground(new java.awt.Color(30, 30, 30));
        jMenu5.setText("Ajuda");
        jMenuBar1.add(jMenu5);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void menuGerirCarteirasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuGerirCarteirasActionPerformed
        // TODO add your handling code here:
        showWalletPanel();
    }//GEN-LAST:event_menuGerirCarteirasActionPerformed

    private void menuNovaTransacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuNovaTransacaoActionPerformed
        // TODO add your handling code here:
        showTransactionPanel();
    }//GEN-LAST:event_menuNovaTransacaoActionPerformed

    private void menuVerBlockchainActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuVerBlockchainActionPerformed
        // TODO add your handling code here:
        showBlockchainPanel();
    }//GEN-LAST:event_menuVerBlockchainActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        // TODO add your handling code here:
        showMovimentosPanel();
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        javax.swing.UIManager.put("OptionPane.yesButtonText", "Sim");
        javax.swing.UIManager.put("OptionPane.noButtonText", "Não");
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JMenuItem menuGerirCarteiras;
    private javax.swing.JMenu menuHistoricoMovimentos;
    private javax.swing.JMenuItem menuNovaTransacao;
    private javax.swing.JMenuItem menuVerBlockchain;
    // End of variables declaration//GEN-END:variables
}
