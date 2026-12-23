package ma.formations.multiconnector.dtos.bankaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AddBankAccountRequest {
    @NotBlank(message = "rib is required")
    private String rib;
    @NotNull(message = "amount is required")
    private Double amount;
    @NotBlank(message = "customerIdentityRef is required")
    private String customerIdentityRef;
}
