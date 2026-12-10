package com.smallsteps.smallsteps.service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smallsteps.smallsteps.dto.DashboardDTOResponse;
import com.smallsteps.smallsteps.dto.GoalDTOResponse;
import com.smallsteps.smallsteps.dto.SubGoalDTOResponse;
import com.smallsteps.smallsteps.entity.Meta;
import com.smallsteps.smallsteps.entity.SubMeta;
import com.smallsteps.smallsteps.entity.Usuario;
import com.smallsteps.smallsteps.repository.GoalRepository;
import com.smallsteps.smallsteps.repository.UserRepository;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;

    public DashboardService(UserRepository userRepository, GoalRepository goalRepository) {
        this.userRepository = userRepository;
        this.goalRepository = goalRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDTOResponse getDashboard(int idUsuario) {
        Usuario usuario = userRepository.findById(idUsuario)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));

        List<Meta> metas = goalRepository.findByUsuarioIdAndConcluidoFalse(idUsuario);

        Map<Integer, List<SubMeta>> subMetasPorMeta = goalRepository
                .findSubMetasByUsuario(idUsuario)
                .stream()
                .collect(Collectors.groupingBy(SubMeta::getIdMeta));

        DashboardDTOResponse dashboard = new DashboardDTOResponse();
        dashboard.streakNum = usuario.getStreakNum();
        dashboard.ultimaAtividade = usuario.getUltimaAtividade();
        dashboard.ultimoPrazo = usuario.getUltimoPrazo();
        dashboard.intervaloAtividade = usuario.getIntervaloAtividade();
        dashboard.proximoIntervalo = usuario.getProximoIntervalo();
        dashboard.cicloDescongelamento = usuario.isCicloDescongelamento();
        dashboard.streakStatus = StreakService.calcularEstado(usuario).name();

        for (Meta meta : metas) {
            GoalDTOResponse goalDto = new GoalDTOResponse();
            goalDto.id = meta.getId();
            goalDto.title = meta.getTitulo();
            goalDto.concluido = meta.isConcluido();
            goalDto.dtInicio = meta.getDtInicio();
            goalDto.dtFim = meta.getDtFim();

            for (SubMeta sub : subMetasPorMeta.getOrDefault(meta.getId(), List.of())) {
                SubGoalDTOResponse subDto = new SubGoalDTOResponse();
                subDto.id = sub.getId();
                subDto.concluido = sub.isConcluido();
                subDto.titulo = sub.getTitulo();
                subDto.dtInicio = sub.getDtInicio();
                subDto.dtFim = sub.getDtFim();
                subDto.pos = sub.getPos();
                goalDto.subMetas.add(subDto);
            }

            dashboard.metas.add(goalDto);
        }

        return dashboard;
    }
}
