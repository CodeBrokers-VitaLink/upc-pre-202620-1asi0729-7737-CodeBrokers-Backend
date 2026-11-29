package com.vitalink.platform.care.domain.services;

import com.vitalink.platform.care.domain.model.aggregates.*;
import com.vitalink.platform.care.domain.model.valueobjects.*;
import java.util.*;
import java.util.stream.Collectors;

/** Applies configured review thresholds, not a diagnosis or an automatic dispatch decision. */
public final class ClinicalUrgency {
  private ClinicalUrgency() {}

  public static boolean requiresImmediateReview(
      Patient patient, List<ClinicalRecord> records, List<MeasurementRange> ranges,
      List<CareAlert> alerts) {
    if (alerts.stream().anyMatch(a -> patient.getId().equals(a.getPatientId())
        && a.getStatus() != AlertStatus.ATTENDED && a.getSeverity() == Severity.HIGH
        && !a.isAmbulanceRequest())) return true;
    if (patient.getAge() < 18) return false;
    var latest = records.stream().filter(r -> patient.getId().equals(r.getPatientId()))
        .sorted(Comparator.comparing(ClinicalRecord::getRecordedAt).reversed())
        .collect(Collectors.toMap(ClinicalRecord::getType, r -> r, (first, next) -> first));
    return latest.values().stream().anyMatch(record -> ranges.stream()
        .filter(range -> range.getId().equals(record.getType())
            && Objects.equals(range.getUnit(), record.getUnit()))
        .anyMatch(range -> critical(record, range)));
  }

  private static boolean critical(ClinicalRecord record, MeasurementRange range) {
    try {
      if ("bloodPressure".equals(record.getType())) {
        var parts = record.getValueText().split("/");
        if (parts.length != 2) return false;
        double systolic = Double.parseDouble(parts[0]), diastolic = Double.parseDouble(parts[1]);
        return systolic > diastolic && (danger(systolic, range.getSystolicDangerBelow(),
            range.getSystolicDangerFrom(), range.getSystolicDangerAtOrBelow())
            || danger(diastolic, range.getDiastolicDangerBelow(),
            range.getDiastolicDangerFrom(), range.getDiastolicDangerAtOrBelow()));
      }
      return danger(Double.parseDouble(record.getValueText()),
          range.getDangerBelow(), range.getDangerFrom(), range.getDangerAtOrBelow());
    } catch (NumberFormatException ignored) { return false; }
  }

  private static boolean danger(double value, Double below, Double from, Double atOrBelow) {
    return Double.isFinite(value) && value > 0 && (
        below != null && value < below || from != null && value >= from
        || atOrBelow != null && value <= atOrBelow);
  }
}
