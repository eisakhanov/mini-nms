package org.project.metric.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.catalog.model.Device;
import org.project.catalog.repository.DeviceRepository;
import org.project.enums.ValueType;
import org.project.metric.dto.event.BooleanMetricEventDto;
import org.project.metric.dto.event.NumericMetricEventDto;
import org.project.metric.model.MetricBooleanValue;
import org.project.metric.model.MetricNumericValue;
import org.project.metric.model.MetricType;
import org.project.metric.repository.MetricBooleanValueRepository;
import org.project.metric.repository.MetricNumericValueRepository;
import org.project.metric.repository.MetricTypeRepository;
import org.project.threshold.service.ThresholdEngineService;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetricServiceTest {

  @Mock
  private MetricNumericValueRepository numericRepository;
  @Mock
  private MetricBooleanValueRepository booleanRepository;
  @Mock
  private DeviceRepository deviceRepository;
  @Mock
  private MetricTypeRepository metricTypeRepository;
  @Mock
  private ThresholdEngineService thresholdEngine;

  @InjectMocks
  private MetricService metricService;

  @Test
  void saveFromEvent_ShouldSaveToNumericRepository_WhenValueTypeIsNumber() {
    NumericMetricEventDto event = new NumericMetricEventDto();
    event.setDeviceId(1L);
    event.setMetricTypeCode("CPU_LOAD");
    event.setValue(new BigDecimal("85.5"));
    event.setTimestamp(ZonedDateTime.now());
    event.setPollStatus("SUCCESS");

    Device device = new Device();
    MetricType metricType = new MetricType();
    metricType.setValueType(ValueType.NUMBER);

    when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
    when(metricTypeRepository.findByCode("CPU_LOAD")).thenReturn(Optional.of(metricType));

    metricService.saveNumeric(event);

    verify(numericRepository, times(1)).save(any(MetricNumericValue.class));
    verify(booleanRepository, never()).save(any(MetricBooleanValue.class));
    verify(thresholdEngine, times(1)).evaluate(eq(device), eq(metricType), eq(new BigDecimal("85.5")), isNull(), isNull());
  }

  @Test
  void saveFromEvent_ShouldSaveToBooleanRepository_WhenValueTypeIsBoolean() {
    BooleanMetricEventDto event = new BooleanMetricEventDto();
    event.setDeviceId(1L);
    event.setMetricTypeCode("DOOR_OPEN");
    event.setValue(true);
    event.setTimestamp(ZonedDateTime.now());
    event.setPollStatus("SUCCESS");

    Device device = new Device();
    MetricType metricType = new MetricType();
    metricType.setValueType(ValueType.BOOLEAN);

    when(deviceRepository.findById(1L)).thenReturn(Optional.of(device));
    when(metricTypeRepository.findByCode("DOOR_OPEN")).thenReturn(Optional.of(metricType));

    metricService.saveBoolean(event);

    verify(booleanRepository, times(1)).save(any(MetricBooleanValue.class));
    verify(numericRepository, never()).save(any(MetricNumericValue.class));
    verify(thresholdEngine, times(1)).evaluate(eq(device), eq(metricType), isNull(), eq(true), isNull());
  }
}