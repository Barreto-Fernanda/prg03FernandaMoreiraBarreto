package br.com.ifba.usuario.funcao;

// Tipo GERAL recebido pelo método: qualquer filha de Usuario serve
import br.com.ifba.usuario.entity.Usuario;

public class ProcessadorUsuario {

    // Recebe o tipo GERAL (Usuario) nunca o tipo concreto (Atendente, TecnicoLaboratorio etç)
    public static String processar(Usuario usuario) {
        return usuario.descricaoFuncao();
    }
}