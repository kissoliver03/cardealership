package hu.mik.pte.prog5.carmanager.dto;

import java.util.List;

public record LoginResponse(
        String username,
        List<String> roles,
        Long customerId,
        String customerFullName,
        boolean regularCustomer
) {
}
