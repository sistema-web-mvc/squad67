package com.squad67.sistema_web_mvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.squad67.sistema_web_mvc.exception.RegraDeNegocioException;
import com.squad67.sistema_web_mvc.model.AvisoForm;
import com.squad67.sistema_web_mvc.model.TipoAviso;
import com.squad67.sistema_web_mvc.service.AvisoService;
import com.squad67.sistema_web_mvc.validator.AvisoFormValidator;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/avisos")
public class AvisoController {

	private final AvisoService service;
	private final AvisoFormValidator validator;

	public AvisoController(AvisoService service, AvisoFormValidator validator) {
		this.service = service;
		this.validator = validator;
	}

	@InitBinder("avisoForm")
	public void configurarBinder(WebDataBinder binder) {
		binder.setDisallowedFields("id");
	}

	@GetMapping
	public String listar(
			@RequestParam(name = "tipo", required = false) TipoAviso tipo,
			@RequestParam(name = "q", required = false) String busca,
			@RequestParam(name = "ordem", required = false) String ordem,
			Model model) {
		model.addAttribute("avisos", service.listarVigentes(tipo, busca, ordem));
		model.addAttribute("tipos", TipoAviso.values());
		model.addAttribute("tipoSelecionado", tipo);
		model.addAttribute("busca", busca);
		model.addAttribute("ordem", ordem);
		return "avisos/lista";
	}

	@GetMapping("/{id}")
	public String detalhe(@PathVariable("id") Long id, Model model) {
		model.addAttribute("aviso", service.buscarPorId(id));
		return "avisos/detalhe";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		model.addAttribute("avisoForm", new AvisoForm());
		carregarOpcoes(model);
		return "avisos/form";
	}

	@PostMapping
	public String criar(@Valid @ModelAttribute("avisoForm") AvisoForm form, BindingResult resultado,
			Model model, RedirectAttributes flash) {
		validator.validate(form, resultado);
		if (!resultado.hasErrors()) {
			try {
				Long id = service.criar(form);
				flash.addFlashAttribute("mensagem", "Aviso criado com sucesso.");
				return "redirect:/avisos/" + id;
			} catch (RegraDeNegocioException e) {
				resultado.rejectValue(e.getCampo(), "regra", e.getMessage());
			}
		}
		carregarOpcoes(model);
		return "avisos/form";
	}

	@GetMapping("/{id}/editar")
	public String editar(@PathVariable("id") Long id, Model model) {
		model.addAttribute("avisoForm", service.buscarFormPorId(id));
		carregarOpcoes(model);
		return "avisos/form";
	}

	@PostMapping("/{id}/editar")
	public String atualizar(@PathVariable("id") Long id, @Valid @ModelAttribute("avisoForm") AvisoForm form,
			BindingResult resultado, Model model, RedirectAttributes flash) {
		form.setId(id);
		validator.validate(form, resultado);
		if (!resultado.hasErrors()) {
			try {
				service.atualizar(id, form);
				flash.addFlashAttribute("mensagem", "Aviso atualizado com sucesso.");
				return "redirect:/avisos/" + id;
			} catch (RegraDeNegocioException e) {
				resultado.rejectValue(e.getCampo(), "regra", e.getMessage());
			}
		}
		carregarOpcoes(model);
		return "avisos/form";
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable("id") Long id, RedirectAttributes flash) {
		service.excluir(id);
		flash.addFlashAttribute("mensagem", "Aviso excluído com sucesso.");
		return "redirect:/avisos";
	}

	private void carregarOpcoes(Model model) {
		model.addAttribute("tipos", TipoAviso.values());
		model.addAttribute("campi", service.listarCampi());
		model.addAttribute("turmas", service.listarTurmas());
		model.addAttribute("espacos", service.listarEspacos());
		model.addAttribute("autores", service.listarAutores());
	}

}