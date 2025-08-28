package com.example.hrds.service;

import com.example.hrds.domain.entity.NumberSequence;
import com.example.hrds.repository.NumberSequenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class NumberingServiceTest {

    @Autowired
    private NumberingService numberingService;

    @Autowired
    private NumberSequenceRepository numberSequenceRepository;

    @Test
    void shouldGenerateSequentialNumbers() {
        String docType = "TEST_DOC";

        if (numberSequenceRepository.findByDocType(docType).isEmpty()) {
            NumberSequence sequence = new NumberSequence();
            sequence.setDocType(docType);
            sequence.setPattern("TEST-{yyyy}-{seq}");
            sequence.setLastValue(0);
            numberSequenceRepository.save(sequence);
        }

        String number1 = numberingService.generateNumber(docType);
        String number2 = numberingService.generateNumber(docType);
        String number3 = numberingService.generateNumber(docType);

        assertThat(number1).matches("TEST-\\d{4}-0001");
        assertThat(number2).matches("TEST-\\d{4}-0002");
        assertThat(number3).matches("TEST-\\d{4}-0003");

        assertThat(number1).isNotEqualTo(number2);
        assertThat(number2).isNotEqualTo(number3);
    }

    @Test
    void shouldHandleConcurrentNumberGeneration() throws Exception {
        String docType = "CONCURRENT_TEST";

        NumberSequence sequence = new NumberSequence();
        sequence.setDocType(docType);
        sequence.setPattern("CONC-{yyyy}-{seq}");
        sequence.setLastValue(0);
        numberSequenceRepository.save(sequence);

        ExecutorService executor = Executors.newFixedThreadPool(10);

        CompletableFuture<String>[] futures = IntStream.range(0, 20)
            .mapToObj(i -> CompletableFuture.supplyAsync(() ->
                numberingService.generateNumber(docType), executor))
            .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();

        String[] numbers = new String[futures.length];
        for (int i = 0; i < futures.length; i++) {
            numbers[i] = futures[i].get();
        }

        executor.shutdown();

        assertThat(numbers).hasSize(20);
        assertThat(numbers).doesNotHaveDuplicates();

        for (String number : numbers) {
            assertThat(number).matches("CONC-\\d{4}-\\d{4}");
        }
    }

    @Test
    void shouldFormatNumbersWithDifferentPatterns() {
        createSequenceIfNotExists("DATE_PATTERN", "DOC-{yyyyMMdd}-{seq}");
        createSequenceIfNotExists("SIMPLE_PATTERN", "S-{seq}");
        createSequenceIfNotExists("MONTH_PATTERN", "M{MM}-{yyyy}-{seq}");

        String dateNumber = numberingService.generateNumber("DATE_PATTERN");
        String simpleNumber = numberingService.generateNumber("SIMPLE_PATTERN");
        String monthNumber = numberingService.generateNumber("MONTH_PATTERN");

        assertThat(dateNumber).matches("DOC-\\d{8}-\\d{4}"); // DOC-20240129-0001
        assertThat(simpleNumber).matches("S-\\d{4}"); // S-0001
        assertThat(monthNumber).matches("M\\d{2}-\\d{4}-\\d{4}"); // M01-2024-0001
    }

    @Test
    void shouldIncrementLastValueCorrectly() {
        String docType = "INCREMENT_TEST";
        createSequenceIfNotExists(docType, "INC-{seq}");

        numberingService.generateNumber(docType);
        numberingService.generateNumber(docType);
        numberingService.generateNumber(docType);

        NumberSequence sequence = numberSequenceRepository.findByDocType(docType).orElseThrow();
        assertThat(sequence.getLastValue()).isEqualTo(3);
    }

    private void createSequenceIfNotExists(String docType, String pattern) {
        if (numberSequenceRepository.findByDocType(docType).isEmpty()) {
            NumberSequence sequence = new NumberSequence();
            sequence.setDocType(docType);
            sequence.setPattern(pattern);
            sequence.setLastValue(0);
            numberSequenceRepository.save(sequence);
        }
    }
}
