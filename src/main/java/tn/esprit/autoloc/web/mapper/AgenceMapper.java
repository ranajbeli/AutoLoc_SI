package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {
    AgenceDto toDto(Agence agence);

    List<AgenceDto> toDtoList(List<Agence> agences);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    @Mapping(target = "effectif", ignore = true)
    Agence toEntity(AgenceDto dto);
}
