package ui;

import java.awt.Image;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.edu.modelo.Contato;

/**
 * JanelaAgenda: a janela da agenda (a "televisao", como a TelaJogo no jogo).
 * Ela fica aberta o tempo todo e TROCA a tela que aparece dentro dela.
 *
 * Caminho entre as telas:
 *   inicial --(+)--> novo contato --(salvar)--> inicial
 *   inicial --(card ou estrela)--> detalhes --(editar)--> editar --(salvar)--> detalhes
 *   detalhes --(excluir)--> aviso "excluir contato?" --(excluir)--> inicial
 *
 * Ligacao com o back-end: quando uma tela pede para salvar, editar,
 * excluir ou favoritar, a janela chama o RepositorioContatos, que chama
 * a AgendaController e a ContatoDAO (que gravam no MySQL).
 */
public class JanelaAgenda extends JFrame {

    private TelaInicial telaInicial;
    private RepositorioContatos repositorio; // a ponte com o back-end

    // Sem login (testando so a agenda): usa o usuario "adm", como a Principal da equipe
    public JanelaAgenda() {
        this("adm");
    }

    // Com login: cada usuario ve so os contatos dele
    public JanelaAgenda(String loginUsuario) {
        super("Agenda de Contatos • Carroll Studios");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // icone da janela (o simbolo da Carroll Studios)
        java.net.URL caminho = getClass().getResource("/images/logo-simbolo.png");
        if (caminho != null) {
            List<Image> icones = new ArrayList<>();
            icones.add(new ImageIcon(caminho).getImage());
            setIconImages(icones);
        }

        repositorio = new RepositorioContatos(loginUsuario); // conecta antes de abrir a lista
        if (repositorio.isModoExemplo()) {
            setTitle(getTitle() + " • modo exemplo (sem banco)");
        }

        telaInicial = new TelaInicial(this);
        trocarTela(telaInicial);
        pack();                       // ajusta a janela ao tamanho da tela
        setLocationRelativeTo(null);  // abre no meio do monitor

        if (repositorio.isModoExemplo()) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível conectar ao banco de dados (MySQL).\n"
                    + "A agenda abriu no modo exemplo: os contatos são de teste\n"
                    + "e nada é salvo quando a janela fecha.",
                    "Modo exemplo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------- TROCAR DE TELA ----------

    public void mostrarInicial() {
        telaInicial.atualizar(); // redesenha (algum favorito pode ter mudado)
        trocarTela(telaInicial);
    }

    public void mostrarNovoContato() {
        trocarTela(new TelaNovoContato(this));
    }

    public void mostrarDetalhes(Contato contato) {
        trocarTela(new TelaDetalhes(this, contato));
    }

    public void mostrarEditar(Contato contato) {
        trocarTela(new TelaEditarContato(this, contato));
    }

    // ---------- AVISO "EXCLUIR CONTATO?" ----------

    public void perguntarExcluir(Contato contato) {
        setGlassPane(new AvisoExcluir(this, contato));
        getGlassPane().setVisible(true);
    }

    public void fecharAviso() {
        getGlassPane().setVisible(false);
    }

    // ---------- O QUE AS TELAS PEDEM (chamadas ao back-end) ----------

    // lista de contatos para a tela inicial   (back-end: listar)
    public List<Contato> listarContatos() {
        try {
            return repositorio.listar();
        } catch (Exception e) {
            mostrarErro("listar os contatos", e);
            return new ArrayList<>();
        }
    }

    // novo contato -> "salvar contato"   (back-end: adicionar)
    public void salvarNovoContato(Contato novo) {
        try {
            if (repositorio.adicionar(novo)) {
                telaInicial.recarregar();
                mostrarInicial();
                telaInicial.destacarPeloNome(novo.getNome());
            } else {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar o contato.");
            }
        } catch (Exception e) {
            mostrarErro("salvar o contato", e);
        }
    }

    // editar contato -> "salvar alteracoes"   (back-end: alterar)
    public void salvarEdicao(Contato antigo, Contato alterado) {
        try {
            if (repositorio.alterar(alterado)) {
                telaInicial.recarregar();
                mostrarDetalhes(alterado);
            } else {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar as alterações.");
            }
        } catch (Exception e) {
            mostrarErro("salvar as alterações", e);
        }
    }

    // estrela de favorito (no card ou nos detalhes)   (back-end: alterar favorito)
    public void salvarFavorito(Contato contato) {
        try {
            repositorio.salvarFavorito(contato);
        } catch (Exception e) {
            mostrarErro("salvar o favorito", e);
        }
    }

    // aviso -> "excluir"   (back-end: excluir)
    public void excluirContato(Contato contato) {
        fecharAviso();
        try {
            repositorio.excluir(contato);
            telaInicial.recarregar();
        } catch (Exception e) {
            mostrarErro("excluir o contato", e);
        }
        mostrarInicial();
    }

    // Mensagem de erro quando o banco nao responde
    private void mostrarErro(String acao, Exception e) {
        JOptionPane.showMessageDialog(this,
                "Não foi possível " + acao + ".\n" + e.getMessage(),
                "Erro no banco de dados", JOptionPane.ERROR_MESSAGE);
    }

    // Tira a tela atual e coloca a nova no lugar
    private void trocarTela(JPanel tela) {
        setContentPane(tela);
        revalidate();
        repaint();
    }
}
