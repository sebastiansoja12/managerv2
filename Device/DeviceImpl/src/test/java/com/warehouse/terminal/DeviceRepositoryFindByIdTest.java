package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.repository.Criteria;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.terminal.domain.exception.DeviceNotFoundException;
import com.warehouse.terminal.infrastructure.adapter.secondary.MobileRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.ScannerRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.TerminalRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.MobileEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.ScannerEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.TerminalEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.ModelToEntityMapper;

class DeviceRepositoryFindByIdTest {

    @Test
    void shouldThrowDeviceNotFoundWhenMobileDoesNotExist() {
        final OperatorFilteredRepository<MobileEntity> repository = mock(OperatorFilteredRepository.class);
        final Criteria<MobileEntity> criteria = mock(Criteria.class, RETURNS_SELF);
        when(repository.createCriteria(MobileEntity.class)).thenReturn(criteria);
        when(criteria.one()).thenReturn(Optional.empty());
        final MobileRepositoryImpl mobileRepository = new MobileRepositoryImpl(repository,
                mock(NoOperatorContextRepository.class), mock(ModelToEntityMapper.class), mock(EntityToModelMapper.class));

        assertThrows(DeviceNotFoundException.class, () -> mobileRepository.findById(new DeviceId("MB:missing")));
    }

    @Test
    void shouldThrowDeviceNotFoundWhenTerminalDoesNotExist() {
        final OperatorFilteredRepository<TerminalEntity> repository = mock(OperatorFilteredRepository.class);
        final Criteria<TerminalEntity> criteria = mock(Criteria.class, RETURNS_SELF);
        when(repository.createCriteria(TerminalEntity.class)).thenReturn(criteria);
        when(criteria.one()).thenReturn(Optional.empty());
        final TerminalRepositoryImpl terminalRepository = new TerminalRepositoryImpl(repository,
                mock(NoOperatorContextRepository.class), mock(ModelToEntityMapper.class), mock(EntityToModelMapper.class));

        assertThrows(DeviceNotFoundException.class, () -> terminalRepository.findById(new DeviceId("TM:missing")));
    }

    @Test
    void shouldThrowDeviceNotFoundWhenScannerDoesNotExist() {
        final OperatorFilteredRepository<ScannerEntity> repository = mock(OperatorFilteredRepository.class);
        final Criteria<ScannerEntity> criteria = mock(Criteria.class, RETURNS_SELF);
        when(repository.createCriteria(ScannerEntity.class)).thenReturn(criteria);
        when(criteria.one()).thenReturn(Optional.empty());
        final ScannerRepositoryImpl scannerRepository = new ScannerRepositoryImpl(repository,
                mock(NoOperatorContextRepository.class), mock(ModelToEntityMapper.class), mock(EntityToModelMapper.class));

        assertThrows(DeviceNotFoundException.class, () -> scannerRepository.findById(new DeviceId("SC:missing")));
    }
}
