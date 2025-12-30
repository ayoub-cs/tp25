package com.example.voiture.controller;

import com.example.voiture.client.ClientServiceClient;
import com.example.voiture.model.Client;
import com.example.voiture.model.Voiture;
import com.example.voiture.repository.VoitureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/voitures")
@RequiredArgsConstructor
public class VoitureController {

    private final VoitureRepository voitureRepository;
    private final ClientServiceClient clientServiceClient;

    @GetMapping
    public List<Voiture> getAllVoitures() {
        List<Voiture> voitures = voitureRepository.findAll();
        voitures.forEach(v -> {
            if (v.getClientId() != null) {
                try {
                    Client client = clientServiceClient.getClientById(v.getClientId());
                    v.setClient(client);
                } catch (Exception e) {
                    // Client non trouvé ou service indisponible
                }
            }
        });
        return voitures;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Voiture> getVoitureById(@PathVariable Long id) {
        return voitureRepository.findById(id)
                .map(voiture -> {
                    if (voiture.getClientId() != null) {
                        try {
                            Client client = clientServiceClient.getClientById(voiture.getClientId());
                            voiture.setClient(client);
                        } catch (Exception e) {
                            // Client non trouvé ou service indisponible
                        }
                    }
                    return ResponseEntity.ok(voiture);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    public List<Voiture> getVoituresByClientId(@PathVariable Long clientId) {
        return voitureRepository.findByClientId(clientId);
    }

    @PostMapping
    public Voiture createVoiture(@RequestBody Voiture voiture) {
        return voitureRepository.save(voiture);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Voiture> updateVoiture(@PathVariable Long id, @RequestBody Voiture voitureDetails) {
        return voitureRepository.findById(id)
                .map(voiture -> {
                    voiture.setMarque(voitureDetails.getMarque());
                    voiture.setModele(voitureDetails.getModele());
                    voiture.setMatricule(voitureDetails.getMatricule());
                    voiture.setClientId(voitureDetails.getClientId());
                    return ResponseEntity.ok(voitureRepository.save(voiture));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVoiture(@PathVariable Long id) {
        return voitureRepository.findById(id)
                .map(voiture -> {
                    voitureRepository.delete(voiture);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
