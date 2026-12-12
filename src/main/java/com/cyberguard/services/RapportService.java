package com.cyberguard.services;

import com.cyberguard.models.Incident;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface RapportService {
    void exporterPdf(List<Incident> incidents, Path fichier) throws IOException;
}
