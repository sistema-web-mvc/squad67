package com.squad67.sistema_web_mvc.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.squad67.sistema_web_mvc.exception.RecursoNaoEncontradoException;
import com.squad67.sistema_web_mvc.exception.RegraDeNegocioException;
import com.squad67.sistema_web_mvc.model.Aviso;
import com.squad67.sistema_web_mvc.model.AvisoForm;
import com.squad67.sistema_web_mvc.model.Opcao;
import com.squad67.sistema_web_mvc.model.TipoAviso;
import com.squad67.sistema_web_mvc.repository.AvisoRepository;
import com.squad67.sistema_web_mvc.repository.ReferenciaRepository;

@Service
public class AvisoService {

	private final AvisoRepository repository;
	private final ReferenciaRepository referencias;

	public AvisoService(AvisoRepository repository, ReferenciaRepository referencias) {
		this.repository = repository;
		this.referencias = referencias;
	}

	public List<Aviso> listarVigentes(TipoAviso tipo, String busca, String ordem) {
		return repository.listarVigentes(tipo, busca, ordem);
	}

	public Aviso buscarPorId(Long id) {
		return repository.buscarPorId(id).orElseThrow(() -> naoEncontrado(id));
	}

	public AvisoForm buscarFormPorId(Long id) {
		return repository.buscarFormPorId(id).orElseThrow(() -> naoEncontrado(id));
	}

	public Long criar(AvisoForm form) {
		prepararEValidar(form);
		return repository.inserir(form);
	}

	public void atualizar(Long id, AvisoForm form) {
		prepararEValidar(form);
		if (repository.atualizar(id, form) == 0) {
			throw naoEncontrado(id);
		}
	}

	public void excluir(Long id) {
		if (repository.excluir(id) == 0) {
			throw naoEncontrado(id);
		}
	}

	public List<Opcao> listarCampi() {
		return referencias.listarCampi();
	}

	public List<Opcao> listarTurmas() {
		return referencias.listarTurmas();
	}

	public List<Opcao> listarEspacos() {
		return referencias.listarEspacos();
	}

	public List<Opcao> listarAutores() {
		return referencias.listarAutores();
	}

	private void prepararEValidar(AvisoForm form) {
		String tituloLimpo = form.getTitulo() == null ? "" : form.getTitulo().trim();
		form.setTitulo(tituloLimpo);

		String descricao = form.getDescricao();
		form.setDescricao(descricao == null || descricao.isBlank() ? null : descricao.trim());

		if (form.getExpiraEm() != null && !form.getExpiraEm().isAfter(LocalDateTime.now())) {
			throw new RegraDeNegocioException("expiraEm", "A data de expiração deve ser futura.");
		}

		if (!referencias.existeCampus(form.getCampusId())) {
			throw new RegraDeNegocioException("campusId", "Esse campus não existe.");
		}
		if (!referencias.existeAutor(form.getAutorId())) {
			throw new RegraDeNegocioException("autorId", "Essa pessoa não pode publicar avisos.");
		}
		if (form.getTurmaId() != null && !referencias.turmaPertenceAoCampus(form.getTurmaId(), form.getCampusId())) {
			throw new RegraDeNegocioException("turmaId", "Essa turma não pertence ao campus escolhido.");
		}
		if (form.getEspacoId() != null && !referencias.espacoPertenceAoCampus(form.getEspacoId(), form.getCampusId())) {
			throw new RegraDeNegocioException("espacoId", "Esse local não pertence ao campus escolhido.");
		}
	}

	private RecursoNaoEncontradoException naoEncontrado(Long id) {
		return new RecursoNaoEncontradoException("Aviso " + id + " não encontrado");
	}

}