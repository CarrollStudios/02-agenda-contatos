package ui;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import banco.dao.ContatoDAO;
import br.edu.controle.AgendaController;
import br.edu.modelo.Contato;

/**
 * RepositorioContatos: a "ponte" entre as telas (front-end) e o back-end.
 *
 * As telas nunca falam direto com o banco. Elas pedem para esta classe,
 * que chama a AgendaController (Isabelly), que chama a ContatoDAO (Hadassa),
 * que le e grava no MySQL:
 *
 *     telas -> RepositorioContatos -> AgendaController -> ContatoDAO -> MySQL
 *
 * Se o computador NAO tiver o MySQL configurado (sem o config.properties ou
 * sem o conector), a agenda abre no MODO EXEMPLO: usa contatos de exemplo
 * guardados so na memoria, e avisa que nada esta sendo salvo.
 */
public class RepositorioContatos {

    private AgendaController controller;     // o back-end (null no modo exemplo)
    private boolean modoExemplo = false;
    private List<Contato> exemplo;            // so no modo exemplo
    private int proximoId = 1;                // so no modo exemplo

    public RepositorioContatos(String loginUsuario) {
        try {
            controller = new AgendaController(new ContatoDAO(), loginUsuario);
            controller.listarContatos(); // teste: se o banco nao responder, cai no catch
        } catch (Exception e) {
            ligarModoExemplo();
        }
    }

    public boolean isModoExemplo() {
        return modoExemplo;
    }

    // ---------- O QUE AS TELAS PEDEM ----------

    // LISTAR: devolve todos os contatos do usuario
    public List<Contato> listar() throws Exception {
        if (modoExemplo) {
            return new ArrayList<>(exemplo);
        }
        return new ArrayList<>(controller.listarContatos());
    }

    // ADICIONAR: grava um contato novo
    public boolean adicionar(Contato contato) throws Exception {
        if (modoExemplo) {
            contato.setIdContato(proximoId++);
            exemplo.add(contato);
            return true;
        }
        return controller.adicionarContato(contato);
    }

    // ALTERAR: atualiza um contato que ja existe (pelo id)
    public boolean alterar(Contato contato) throws Exception {
        if (modoExemplo) {
            for (int i = 0; i < exemplo.size(); i++) {
                if (exemplo.get(i).getIdContato() == contato.getIdContato()) {
                    exemplo.set(i, contato);
                    return true;
                }
            }
            return false;
        }
        return controller.atualizarContato(contato);
    }

    // EXCLUIR: apaga um contato (pelo id)
    public boolean excluir(Contato contato) throws Exception {
        if (modoExemplo) {
            return exemplo.removeIf(c -> c.getIdContato() == contato.getIdContato());
        }
        return controller.excluirContato(contato.getIdContato());
    }

    // FAVORITO: guarda se o contato e favorito ou nao
    public boolean salvarFavorito(Contato contato) throws Exception {
        if (modoExemplo) {
            return true; // na memoria o objeto ja mudou
        }
        return controller.alterarFavorito(contato.getIdContato(), contato.isFavorito());
    }

    // ---------- MODO EXEMPLO (sem banco) ----------

    private void ligarModoExemplo() {
        modoExemplo = true;
        controller = null;
        exemplo = new ArrayList<>();
        exemplo.add(criar("ana lima", "(85) 99811-2233", "ana@email.com", "prima", "05/08", true));
        exemplo.add(criar("bruno costa", "(85) 99123-4567", "bruno@email.com", "colega de POO", "12/03", true));
        exemplo.add(criar("carla dias", "(85) 98234-1122", "carla@email.com", "", "20/11", false));
        exemplo.add(criar("diego alves", "(85) 99876-5544", "diego@email.com", "vizinho", "", true));
        exemplo.add(criar("lia souza", "(85) 98765-4321", "lia@email.com", "melhor amiga", "02/02", true));
        exemplo.add(criar("theo martins", "(85) 99654-7788", "theo@email.com", "", "", true));
    }

    private Contato criar(String nome, String celular, String email,
                          String observacao, String aniversario, boolean favorito) {
        Contato c = new Contato(nome, celular, email);
        c.setObservacao(observacao);
        LocalDate data = Aniversario.deTexto(aniversario);
        c.setAniversario(data);
        c.setFavorito(favorito);
        c.setIdContato(proximoId++);
        return c;
    }
}
