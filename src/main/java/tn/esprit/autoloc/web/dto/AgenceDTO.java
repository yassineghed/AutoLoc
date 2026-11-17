package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgenceDTO {

    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    private String ville;

    private String adresse;

    private String telephone;

}
