package com.example.hrds.service;

import com.example.hrds.domain.entity.NumberSequence;
import com.example.hrds.repository.NumberSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class NumberingService {

    private final NumberSequenceRepository numberSequenceRepository;

    @Transactional
    public String generateNumber(String docType) {
        NumberSequence sequence = numberSequenceRepository.findByDocTypeForUpdate(docType)
            .orElseThrow(() -> new RuntimeException("Number sequence not found for type: " + docType));

        sequence.setLastValue(sequence.getLastValue() + 1);
        sequence.setUpdatedAt(LocalDateTime.now());
        numberSequenceRepository.save(sequence);

        return formatNumber(sequence.getPattern(), sequence.getLastValue());
    }

    private String formatNumber(String pattern, Integer value) {
        LocalDateTime now = LocalDateTime.now();

        String result = pattern
            .replace("{yyyy}", now.format(DateTimeFormatter.ofPattern("yyyy")))
            .replace("{yyyyMMdd}", now.format(DateTimeFormatter.ofPattern("yyyyMMdd")))
            .replace("{MM}", now.format(DateTimeFormatter.ofPattern("MM")))
            .replace("{dd}", now.format(DateTimeFormatter.ofPattern("dd")))
            .replace("{seq}", String.format("%04d", value));

        return result;
    }
}
