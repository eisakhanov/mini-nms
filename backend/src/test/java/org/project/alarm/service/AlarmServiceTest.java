package org.project.alarm.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.alarm.model.Alarm;
import org.project.alarm.repository.AlarmRepository;
import org.project.enums.AlarmStatus;
import org.project.exception.exceptions.BadRequestException;
import org.project.exception.exceptions.ResourceNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlarmServiceTest {

  @Mock
  private AlarmRepository alarmRepository;

  @InjectMocks
  private AlarmService alarmService;

  @Test
  void acknowledge_ShouldThrow_WhenAlarmNotFound() {
    when(alarmRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> alarmService.acknowledge(999L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Alarm not found");
  }

  @Test
  void acknowledge_ShouldThrow_WhenAlarmIsNotOpen() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.ACK); // уже подтвержден
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));

    assertThatThrownBy(() -> alarmService.acknowledge(1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Only OPEN alarms can be acknowledged");
  }

  @Test
  void acknowledge_ShouldChangeStatusToAck_WhenAlarmIsOpen() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.OPEN);
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));
    when(alarmRepository.save(any(Alarm.class))).thenAnswer(inv -> inv.getArgument(0));

    Alarm result = alarmService.acknowledge(1L);

    assertThat(result.getStatus()).isEqualTo(AlarmStatus.ACK);
    assertThat(result.getAckedAt()).isNotNull();
    verify(alarmRepository, times(1)).save(alarm);
  }

  @Test
  void resolve_ShouldThrow_WhenAlarmIsClosed() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.CLOSED);
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));

    assertThatThrownBy(() -> alarmService.resolve(1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Only OPEN or ACK alarms can be resolved");
  }

  @Test
  void resolve_ShouldChangeStatusToResolved_WhenAlarmIsAck() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.ACK);
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));
    when(alarmRepository.save(any(Alarm.class))).thenAnswer(inv -> inv.getArgument(0));

    Alarm result = alarmService.resolve(1L);

    assertThat(result.getStatus()).isEqualTo(AlarmStatus.RESOLVED);
    assertThat(result.getResolvedAt()).isNotNull();
  }

  @Test
  void close_ShouldThrow_WhenAlarmIsNotResolved() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.OPEN);
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));

    assertThatThrownBy(() -> alarmService.close(1L))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Only RESOLVED alarms can be closed");
  }

  @Test
  void close_ShouldChangeStatusToClosed_WhenAlarmIsResolved() {
    Alarm alarm = new Alarm();
    alarm.setId(1L);
    alarm.setStatus(AlarmStatus.RESOLVED);
    when(alarmRepository.findById(1L)).thenReturn(Optional.of(alarm));
    when(alarmRepository.save(any(Alarm.class))).thenAnswer(inv -> inv.getArgument(0));

    Alarm result = alarmService.close(1L);

    assertThat(result.getStatus()).isEqualTo(AlarmStatus.CLOSED);
    assertThat(result.getClosedAt()).isNotNull();
  }
}