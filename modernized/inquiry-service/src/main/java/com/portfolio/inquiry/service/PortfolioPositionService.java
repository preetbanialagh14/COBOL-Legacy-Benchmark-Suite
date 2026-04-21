package com.portfolio.inquiry.service;

import com.portfolio.inquiry.config.ResilienceConfig;
import com.portfolio.inquiry.dto.PortfolioPositionResponse;
import com.portfolio.inquiry.dto.PortfolioPositionResponse.PositionLine;
import com.portfolio.inquiry.exception.PositionNotFoundException;
import com.portfolio.inquiry.model.PositionRecord;
import com.portfolio.inquiry.repository.PositionRepository;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Replaces src/programs/online/INQPORT.cbl.
 *
 * - P100-INIT-PROGRAM / P200-GET-POSITION (lines 57-84): look up the
 *   position by account number via JPA (instead of VSAM POSFILE READ).
 * - P900-NOT-FOUND (lines 96-101): surfaced as {@link PositionNotFoundException}.
 * - P999-ERROR-ROUTINE (lines 103-109): any unchecked exception bubbles up
 *   to the global exception handler (ERRHNDL.cbl equivalent).
 */
@Service
public class PortfolioPositionService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioPositionService.class);
    private static final String PROGRAM_ID = "INQPORT";

    private final PositionRepository positionRepository;

    public PortfolioPositionService(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    @Transactional(readOnly = true)
    @Retry(name = ResilienceConfig.DB2_RECV_RETRY)
    public PortfolioPositionResponse getPosition(String accountNo) {
        String traceId = UUID.randomUUID().toString();
        log.info("[{}] {} P200-GET-POSITION account={}", traceId, PROGRAM_ID, accountNo);

        List<PositionRecord> positions =
            positionRepository.findByAccountNoOrderByPositionDateDesc(accountNo);

        if (positions.isEmpty()) {
            // Matches INQPORT.cbl P900-NOT-FOUND "Position not found for account".
            throw new PositionNotFoundException(accountNo);
        }

        List<PositionLine> lines = positions.stream()
            .map(p -> new PositionLine(
                p.getInvestmentId(),
                p.getInvestmentName(),
                p.getQuantity(),
                p.getCostBasis(),
                p.getMarketValue(),
                p.getCurrencyCode(),
                p.getStatus(),
                p.getPositionDate()))
            .toList();

        return PortfolioPositionResponse.ok(accountNo, lines, traceId);
    }
}
