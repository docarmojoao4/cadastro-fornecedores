package br.fatec.ecommerce.controller;

import br.fatec.ecommerce.facade.IFachada;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.FornecedorFiltro;
import br.fatec.ecommerce.util.UsuarioContexto;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Controller do MVC: traduz HTTP para chamadas à Fachada. Não contém regra de negócio. */
@RestController
@RequestMapping("/api")
public class FornecedorController {

    private final IFachada fachada;
    private final UsuarioContexto usuario;

    public FornecedorController(IFachada fachada, UsuarioContexto usuario) {
        this.fachada = fachada;
        this.usuario = usuario;
    }

    @GetMapping("/fornecedores")
    public List<Fornecedor> consultar(FornecedorFiltro filtro) {
        return fachada.consultar(filtro);
    }

    @GetMapping("/fornecedores/{id}")
    public Fornecedor visualizar(@PathVariable Long id) {
        return fachada.visualizar(id);
    }

    @PostMapping("/fornecedores")
    @ResponseStatus(HttpStatus.CREATED)
    public Fornecedor salvar(@RequestBody Fornecedor fornecedor) {
        return fachada.salvar(fornecedor);
    }

    @PutMapping("/fornecedores/{id}")
    public Fornecedor alterar(@PathVariable Long id, @RequestBody Fornecedor fornecedor) {
        return fachada.alterar(id, fornecedor);
    }

    @PostMapping("/fornecedores/{id}/inativar")
    public Fornecedor inativar(@PathVariable Long id, @RequestBody AlteracaoStatusRequest req) {
        return fachada.inativar(id, req.categoriaId(), req.justificativa());
    }

    @PostMapping("/fornecedores/{id}/ativar")
    public Fornecedor ativar(@PathVariable Long id, @RequestBody AlteracaoStatusRequest req) {
        return fachada.ativar(id, req.categoriaId(), req.justificativa());
    }

    /** Demonstra a RN0086: só fornecedor ATIVO pode ser informado em entrada em estoque. */
    @GetMapping("/fornecedores/{id}/entrada-estoque")
    public Map<String, String> validarEntradaEstoque(@PathVariable Long id) {
        fachada.validarEntradaEstoque(id);
        return Map.of("mensagem", "Fornecedor ativo: entrada em estoque permitida.");
    }

    @GetMapping("/dominios")
    public Map<String, List<? extends EntidadeDominio>> dominios() {
        return fachada.dominios();
    }

    @GetMapping("/usuario")
    public Map<String, Object> usuario() {
        return Map.of("nome", usuario.nome(), "perfil", usuario.perfil(), "permissoes", usuario.permissoes());
    }
}
