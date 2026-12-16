package br.com.ifba.amostra.enums;

// Lombok: gera o getDescricao() em tempo de compilação
import lombok.Getter;
// Lombok: gera o construtor que recebe a descrição
import lombok.RequiredArgsConstructor;

// Representa os estados possíveis do ciclo de vida de uma amostra (RF04).
// O texto entre parênteses é o que aparece para o usuário nas telas e mensagens
@Getter
@RequiredArgsConstructor
public enum StatusAmostra {
    RECEBIDA("Recebida"),
    EM_ANALISE("Em Análise"),
    ANALISE_CONCLUIDA("Análise Concluída"),
    LAUDO_LIBERADO("Laudo Liberado"),
    REJEITADA("Rejeitada");

    private final String descricao;

    // RF04: a sequência Recebida -> Em Análise -> Análise Concluída -> Laudo Liberado.
    // Devolve null nos status finais, que não têm próximo
    public StatusAmostra proximo() {
        return switch (this) {
            case RECEBIDA -> EM_ANALISE;
            case EM_ANALISE -> ANALISE_CONCLUIDA;
            case ANALISE_CONCLUIDA -> LAUDO_LIBERADO;
            case LAUDO_LIBERADO, REJEITADA -> null;
        };
    }

    // Status final: a amostra não muda mais
    public boolean isFinal() {
        return proximo() == null;
    }
}
