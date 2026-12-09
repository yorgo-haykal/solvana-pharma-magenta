package magenta.solvanapharma.mapper;

import magenta.solvanapharma.dto.RegionResponse;
import magenta.solvanapharma.model.Region;
import org.springframework.stereotype.Component;

@Component
public class RegionMapper {

    public RegionResponse toResponse(Region region) {
        return new RegionResponse(
                region.getId(),
                region.getName(),
                region.getCountry(),
                region.getCode(),
                region.isActive());
    }
}