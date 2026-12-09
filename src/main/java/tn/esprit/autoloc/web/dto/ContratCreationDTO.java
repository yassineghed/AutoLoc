package tn.esprit.autoloc.web.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContratCreationDTO extends ContratDTO {

    private List<PaiementDTO> paiements;
}
