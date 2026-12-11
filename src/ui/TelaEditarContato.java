package ui;

import br.edu.modelo.Contato;

/**
 * TelaEditarContato: o formulario para alterar um contato.
 *
 * HERANCA: "extends TelaNovoContato" quer dizer que esta tela E um
 * formulario de contato. Ela herda TUDO (campos, avatar, favorito,
 * validacao, botao) e so muda o que e diferente.
 *
 * SOBRESCRITA (@Override): os metodos tituloDaTela(), fraseDaTela(),
 * textoDoBotao(), voltar() e concluir() existem na classe mae,
 * e aqui nos escrevemos uma versao nova deles.
 */
public class TelaEditarContato extends TelaNovoContato {

    private Contato original; // o contato como estava antes de editar

    public TelaEditarContato(JanelaAgenda janela, Contato original) {
        super(janela); // "super": monta o formulario da classe mae primeiro
        this.original = original;

        // preenche os campos com os dados que o contato ja tem
        campoNome.setTexto(Aniversario.semNulo(original.getNome()));
        campoCelular.setTexto(Aniversario.semNulo(original.getTelefone()));
        campoEmail.setTexto(Aniversario.semNulo(original.getEmail()));
        campoAniversario.setTexto(Aniversario.paraTexto(original.getAniversario()));
        campoObservacao.setTexto(Aniversario.semNulo(original.getObservacao()));
        setFavorito(original.isFavorito());
    }

    @Override
    protected String tituloDaTela() {
        return "editar contato";
    }

    @Override
    protected String fraseDaTela() {
        return "ajuste o brilho desta estrela";
    }

    @Override
    protected String textoDoBotao() {
        return "salvar alterações";
    }

    // Seta de voltar: volta para os detalhes, sem mudar nada
    @Override
    protected void voltar() {
        janela.mostrarDetalhes(original);
    }

    // Salvar: manda o contato alterado para o back-end (que atualiza no MySQL).
    // O id diz ao banco QUAL contato mudar, entao o alterado leva o id do original.
    @Override
    protected void concluir(Contato alterado) {
        alterado.setIdContato(original.getIdContato());
        janela.salvarEdicao(original, alterado);
    }
}
