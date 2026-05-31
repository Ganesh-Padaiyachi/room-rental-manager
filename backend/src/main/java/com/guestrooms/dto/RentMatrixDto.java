package com.guestrooms.dto;

import java.util.List;
import java.util.Map;

public record RentMatrixDto(
        List<StaySummaryDto> columns,
        List<MatrixRowDto> rows,
        Map<String, Map<Long, MatrixCellDto>> cells
) {}
