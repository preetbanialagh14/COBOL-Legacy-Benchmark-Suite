package com.portfolio.model;

import com.portfolio.model.converters.ReturnCodeStatusConverter;
import com.portfolio.model.enums.ReturnCodeStatus;
import com.portfolio.model.keys.ReturnCodeKey;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** JPA entity for {@code RTNCODES} from {@code src/database/db2/RTNCODES.sql}. */
@Entity
@Table(name = "RTNCODES")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnCode {

    @EmbeddedId
    private ReturnCodeKey id;

    @Column(name = "RETURN_CODE", nullable = false)
    private int returnCode;

    @Column(name = "HIGHEST_CODE", nullable = false)
    private int highestCode;

    @Convert(converter = ReturnCodeStatusConverter.class)
    @Column(name = "STATUS_CODE", length = 1, nullable = false)
    private ReturnCodeStatus statusCode;

    @Column(name = "MESSAGE_TEXT", length = 80)
    private String messageText;
}
