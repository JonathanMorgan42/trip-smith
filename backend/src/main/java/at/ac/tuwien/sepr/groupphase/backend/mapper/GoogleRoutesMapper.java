package at.ac.tuwien.sepr.groupphase.backend.mapper;

import at.ac.tuwien.sepr.groupphase.backend.entity.GasType;
import at.ac.tuwien.sepr.groupphase.backend.entity.TransportationMode;
import org.mapstruct.Mapper;
import org.mapstruct.ValueMapping;

@Mapper(componentModel = "spring")
public interface GoogleRoutesMapper {

    @ValueMapping(source = "FLIGHT", target = "TRANSIT") // Flight maps to TRANSIT as fallback
    String mapTransportationMode(TransportationMode mode);


    String mapGasTypeToEmissionType(GasType gasType);
}