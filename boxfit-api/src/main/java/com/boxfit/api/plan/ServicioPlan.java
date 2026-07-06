package com.boxfit.api.plan;

import com.boxfit.api.comun.ManejadorGlobalExcepciones.RecursoNoEncontradoException;
import com.boxfit.api.gimnasio.ContextoGimnasio;
import com.boxfit.api.horario.EntidadHorario;
import com.boxfit.api.horario.RepositorioHorario;
import com.boxfit.api.plan.dto.RespuestaPlan;
import com.boxfit.api.plan.dto.SolicitudCrearPlan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ServicioPlan {

    private final RepositorioPlan repositorioPlan;
    private final RepositorioHorario repositorioHorario;

    public ServicioPlan(RepositorioPlan repositorioPlan, RepositorioHorario repositorioHorario) {
        this.repositorioPlan = repositorioPlan;
        this.repositorioHorario = repositorioHorario;
    }

    public List<RespuestaPlan> listarPlanes() {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        return repositorioPlan.findByGimnasioId(gimnasioId).stream()
            .map(RespuestaPlan::desdeEntidad)
            .toList();
    }

    public RespuestaPlan obtenerPlan(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(id, gimnasioId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));
        return RespuestaPlan.desdeEntidad(plan);
    }

    @Transactional
    public RespuestaPlan crearPlan(SolicitudCrearPlan solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();

        validarCoherenciaTipo(solicitud);

        EntidadPlan plan = new EntidadPlan();
        plan.setGimnasioId(gimnasioId);
        plan.setNombre(solicitud.getNombre());
        plan.setPrecio(solicitud.getPrecio());
        plan.setClasesPorMes(solicitud.getClasesPorMes());
        plan.setDiasDuracion(solicitud.getDiasDuracion());
        plan.setTipo(solicitud.getTipo());
        plan.setEsIlimitado("ILIMITADO".equals(solicitud.getTipo()) || solicitud.isEsIlimitado());
        plan.setDescripcion(solicitud.getDescripcion());
        plan.setBeneficios(solicitud.getBeneficios());
        plan.setEsTrial("PRUEBA".equals(solicitud.getTipo()) || solicitud.isEsTrial());

        if (solicitud.getHorariosIds() != null) {
            List<EntidadHorario> horarios = repositorioHorario.findAllByIdInAndGimnasioId(solicitud.getHorariosIds(), gimnasioId);
            plan.setHorarios(horarios);
        }

        return RespuestaPlan.desdeEntidad(repositorioPlan.save(plan));
    }

    @Transactional
    public RespuestaPlan actualizarPlan(UUID id, SolicitudCrearPlan solicitud) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(id, gimnasioId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));

        validarCoherenciaTipo(solicitud);

        plan.setNombre(solicitud.getNombre());
        plan.setPrecio(solicitud.getPrecio());
        plan.setClasesPorMes(solicitud.getClasesPorMes());
        plan.setDiasDuracion(solicitud.getDiasDuracion());
        plan.setTipo(solicitud.getTipo());
        plan.setEsIlimitado("ILIMITADO".equals(solicitud.getTipo()) || solicitud.isEsIlimitado());
        plan.setDescripcion(solicitud.getDescripcion());
        plan.setBeneficios(solicitud.getBeneficios());
        plan.setEsTrial("PRUEBA".equals(solicitud.getTipo()) || solicitud.isEsTrial());

        if (solicitud.getHorariosIds() != null) {
            List<EntidadHorario> horarios = repositorioHorario.findAllByIdInAndGimnasioId(solicitud.getHorariosIds(), gimnasioId);
            plan.setHorarios(horarios);
        }

        return RespuestaPlan.desdeEntidad(repositorioPlan.save(plan));
    }

    private void validarCoherenciaTipo(SolicitudCrearPlan solicitud) {
        String tipo = solicitud.getTipo();
        if (tipo == null) return;
        if ("ILIMITADO".equals(tipo) && !solicitud.isEsIlimitado() && solicitud.getClasesPorMes() <= 0) {
            throw new RecursoNoEncontradoException("Plan ILIMITADO debe marcar esIlimitado o definir clasesPorMes alto");
        }
        if ("PACK_CLASES".equals(tipo) && solicitud.getClasesPorMes() <= 0) {
            throw new RecursoNoEncontradoException("Plan PACK_CLASES requiere clasesPorMes > 0");
        }
    }

    @Transactional
    public void eliminarPlan(UUID id) {
        UUID gimnasioId = ContextoGimnasio.obtenerGimnasioId();
        EntidadPlan plan = repositorioPlan.findByIdAndGimnasioId(id, gimnasioId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Plan no encontrado"));
        repositorioPlan.delete(plan);
    }
}
