package es.seresco.paca.model;

import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import es.seresco.curvit.model.abstracto.AbstractIdEntity;
import es.seresco.curvit.model.basicos.NivelAcademico;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "academico")
@SequenceGenerator(name = "generator", sequenceName="academico_seq", allocationSize  =1)
public class Academico extends AbstractIdEntity{
	/**
	 * 
	 */
	private static final long serialVersionUID = 948224753543293406L;

	@Column(name = "nombre", nullable = false)
	private String nombre;
	
	@Column(name = "centro", nullable = false)
	private String centro;
	
	@Column(name = "fecha_inicio", nullable = false)
	private Date fechaInicio;
	
	@Column(name = "fecha_fin", nullable = false)
	private Date fechaFin;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_perfil", referencedColumnName = "id")
	private Perfil perfil;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "nivel_academico_id", referencedColumnName = "id")
	private NivelAcademico nivelAcademico;
	
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY ,mappedBy = "academico")
	private List<AcademicoConocimiento> listaConocimientos;
	
	
	
	
}
