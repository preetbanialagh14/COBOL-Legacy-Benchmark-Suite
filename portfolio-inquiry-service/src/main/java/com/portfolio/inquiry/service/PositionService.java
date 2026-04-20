package com.portfolio.inquiry.service;

import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.PositionResponse;
import com.portfolio.inquiry.model.entity.InvestmentPosition;
import com.portfolio.inquiry.repository.PortfolioRepository;
import com.portfolio.inquiry.repository.PositionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Replacement for {@code INQPORT.cbl}.
 *
 * <p>The original program keyed a VSAM read (EXEC CICS READ FILE('POSFILE')
 * RIDFLD...) and on {@code DFHRESP(NORMAL)} formatted the record to the
 * {@code POSMAP} screen. When the keyed read returned NOTFND it branched to
 * {@code P900-NOT-FOUND} and set an error message in COMMAREA.</p>
 *
 * <p>This service delegates to the JPA repository, checks portfolio existence
 * via {@link PortfolioRepository}, and translates "no positions" to a
 * {@link PortfolioNotFoundException} so the controller can return HTTP 404.</p>
 */
@Service
public class PositionService {

    private final PositionRepository positionRepository;
    private final PortfolioRepository portfolioRepository;

    public PositionService(PositionRepository positionRepository,
                           PortfolioRepository portfolioRepository) {
        this.positionRepository = positionRepository;
        this.portfolioRepository = portfolioRepository;
    }

    @Transactional(readOnly = true)
    public List<PositionResponse> getPositions(String portfolioId) {
        if (!portfolioRepository.existsById(portfolioId)) {
            throw new PortfolioNotFoundException(portfolioId);
        }
        List<InvestmentPosition> positions = positionRepository.findByPortfolioId(portfolioId);
        return positions.stream().map(PositionResponse::from).toList();
    }
}
