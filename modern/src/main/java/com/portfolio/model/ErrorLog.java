package com.portfolio.model;

import com.portfolio.model.keys.ErrorLogKey;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/** JPA entity for {@code ERRLOG} from {@code src/database/db2/ERRLOG.sql}. */
@Entity
@Table(name = "ERRLOG")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorLog {

    @EmbeddedId
    private ErrorLogKey id;

    /** ERROR_TYPE CHAR(1) — S=System, A=Application, D=Data. */
    @Column(name = "ERROR_TYPE", length = 1, nullable = false)
    private String errorType;

    /** ERROR_SEVERITY INTEGER — 1=Info, 2=Warn, 3=Error, 4=Severe. */
    @Column(name = "ERROR_SEVERITY", nullable = false)
    private int errorSeverity;

    @Column(name = "ERROR_CODE", length = 8, nullable = false)
    private String errorCode;

    @Column(name = "ERROR_MESSAGE", length = 200, nullable = false)
    private String errorMessage;

    @Column(name = "PROCESS_DATE", nullable = false)
    private LocalDate processDate;

    @Column(name = "PROCESS_TIME", nullable = false)
    private LocalTime processTime;

    @Column(name = "USER_ID", length = 8, nullable = false)
    private String userId;

    @Column(name = "ADDITIONAL_INFO", length = 500)
    private String additionalInfo;
}
