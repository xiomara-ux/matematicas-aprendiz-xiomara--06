package co.sena.adso.longitud.dto;

import java.math.BigDecimal;

public class SumarResponse {

    private BigDecimal total;

    public SumarResponse() {
    }

    public SumarResponse(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
