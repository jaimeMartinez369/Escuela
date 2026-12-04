package com.jaime.escuela.utils;
import com.jaime.escuela.entities.*;
import com.jaime.escuela.enums.DiaSemana;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
public final class TestFixtures {
    private TestFixtures() {}
    public static Grupo grupo() {
        return Grupo.builder().id(2L).periodo("2026-01")
            .curso(Curso.builder().id(3L).nombre("Java").descripcion("Curso").creditos(8).build())
            .maestro(Maestro.builder().id(4L).nombre("Carlos").apellidoPaterno("Garcia").apellidoMaterno("Lopez").email("carlos@escuela.com").telefono("1234567890").build())
            .aula(Aula.builder().id(5L).nombre("Aula 101").capacidad(30).build()).build();
    }
    public static Alumno alumno() {
        return Alumno.builder().id(6L).nombre("Pedro").apellidoPaterno("Garcia").apellidoMaterno("Lopez").email("pedro@escuela.com").matricula("1234567890").build();
    }
    public static Inscripcion inscripcion() {
        return Inscripcion.builder().id(7L).alumno(alumno()).grupo(grupo()).build();
    }
    public static Grupo grupoDb(EntityManager em) {
        Curso c = Curso.crear("Java", "Curso", 8);
        Maestro m = Maestro.crear("Carlos", "Garcia", "Lopez", "carlos@escuela.com", "1234567890");
        Aula a = Aula.crear("Aula 101", 30);
        em.persist(c); em.persist(m); em.persist(a);
        Grupo g = Grupo.crear("2026-01"); g.actualizar(c,m,a,"2026-01"); em.persist(g); em.flush(); return g;
    }
    public static Grupo otroGrupoDb(EntityManager em, Grupo g, String periodo) {
        Curso c = Curso.crear("SQL", "Curso", 6); em.persist(c);
        Grupo otro = Grupo.crear(periodo); otro.actualizar(c,g.getMaestro(),g.getAula(),periodo); em.persist(otro); em.flush(); return otro;
    }
    public static Alumno alumnoDb(EntityManager em, String nombre, String matricula) {
        Alumno a = Alumno.crear(nombre,"Garcia","Lopez"); a.asignarDatosAcademicos(nombre.toLowerCase()+"@escuela.com",matricula); em.persist(a); em.flush(); return a;
    }
    public static Inscripcion inscripcionDb(EntityManager em, Alumno a, Grupo g) {
        Inscripcion i = Inscripcion.crear(); i.actualizar(a,g); em.persist(i); em.flush(); return i;
    }
    public static Calificacion calificacionDb(EntityManager em, Inscripcion i) {
        Calificacion c = Calificacion.crear(new BigDecimal("8.00")); c.asignarDatosInscripcion(i); em.persist(c); i.asignarDatosCalificacion(c); em.flush(); return c;
    }
    public static Horario horarioDb(EntityManager em, Grupo g, DiaSemana d, String inicio, String fin) {
        Horario h = Horario.crear(d,inicio,fin); h.asignarDatosGrupo(g); em.persist(h); em.flush(); return h;
    }
}
