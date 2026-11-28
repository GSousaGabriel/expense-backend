package com.financebackend.financebackend.service;

import com.financebackend.financebackend.dto.FinanceCategoryResponseDTO;

import java.util.List;
import java.util.UUID;

public interface FinanceCategoryService {

    List<FinanceCategoryResponseDTO> getAllAvailableCategories(UUID userId);
}
