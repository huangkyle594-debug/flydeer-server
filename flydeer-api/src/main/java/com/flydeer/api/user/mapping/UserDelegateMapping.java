package com.flydeer.api.user.mapping;

import com.flydeer.contract.user.vo.DelegateVO;
import com.flydeer.repository.mysql.dto.UserDelegateDTO;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserDelegateMapping {

    UserDelegateMapping INSTANCE = Mappers.getMapper(UserDelegateMapping.class);

    default DelegateVO toVO(UserDelegateDTO dto, Map<Long, String> names) {
        return new DelegateVO(
                dto.getId(),
                dto.getDelegatorId(),
                names.get(dto.getDelegatorId()),
                dto.getDelegatedId(),
                names.get(dto.getDelegatedId()),
                dto.getStatus(),
                map(dto.getUpdatedAt()));
    }

    default List<DelegateVO> toVOList(List<UserDelegateDTO> dtos, Map<Long, String> names) {
        return dtos.stream().map(dto -> toVO(dto, names)).toList();
    }

    default Instant map(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant();
    }
}
