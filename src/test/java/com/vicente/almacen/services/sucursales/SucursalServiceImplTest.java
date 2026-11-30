package com.vicente.almacen.services.sucursales;
import com.vicente.almacen.dto.productos.ProductoRequest;
import com.vicente.almacen.dto.productos.ProductoResponse;
import com.vicente.almacen.dto.sucursales.SucursalRequest;
import com.vicente.almacen.dto.sucursales.SucursalResponse;
import com.vicente.almacen.entities.Producto;
import com.vicente.almacen.entities.Sucursal;
import com.vicente.almacen.enums.Categoria;
import com.vicente.almacen.exceptions.ConflictoException;
import com.vicente.almacen.exceptions.DatoInvalidoException;
import com.vicente.almacen.exceptions.RecursoNoEncontradoException;
import com.vicente.almacen.mappers.ProductoMapper;
import com.vicente.almacen.mappers.SucursalMapper;
import com.vicente.almacen.repositories.ProductoRepository;
import com.vicente.almacen.repositories.SucursalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SucursalServiceImplTest {
    @Mock
    private SucursalRepository sucursalRepository;

    @Mock
    private SucursalMapper sucursalMapper;

    @InjectMocks
    private SucursalServiceImpl sucursalService;


    @Test
    void registrar_debeLanzarExcepcion_cuandoYaExisteUnaSucursalConEseNombre() {
        // Arrange
        SucursalRequest request = new SucursalRequest("Sucursal Norte", "Av. Siempre Viva 123");

        when(sucursalRepository.existsByNombreIgnoreCase("Sucursal Norte")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> sucursalService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("Ya existe una sucursal con el nombre: Sucursal Norte");

        verify(sucursalRepository, never()).saveAndFlush(any(Sucursal.class));
        verifyNoInteractions(sucursalMapper);
    }


    @Test
    void registrar_debeGuardarSucursal_cuandoElNombreNoExistePreviamente() {
        // Arrange
        SucursalRequest request = new SucursalRequest("Sucursal Sur", "Calle Falsa 456, Springfield");
        Sucursal sucursal = Sucursal.builder()
                .nombre("Sucursal Sur")
                .direccion("Calle Falsa 456, Springfield")
                .build();
        SucursalResponse response = new SucursalResponse(2L, "Sucursal Sur", "Calle Falsa 456, Springfield");

        when(sucursalMapper.requestAEntidad(request)).thenReturn(sucursal);
        when(sucursalRepository.existsByNombreIgnoreCase("Sucursal Sur")).thenReturn(false);
        when(sucursalMapper.entidadAResponse(sucursal)).thenReturn(response);

        // Act
        SucursalResponse resultado = sucursalService.registrar(request);

        // Assert
        assertThat(resultado).isEqualTo(response);
        verify(sucursalRepository).saveAndFlush(sucursal);
    }

    @Test
    void actualizar_debeLanzarExcepcion_cuandoElNuevoNombreYaLoUsaOtraSucursal() {
        // Arrange: la sucursal con id=1 existe, pero el nombre nuevo ya lo tiene OTRA sucursal
        Sucursal sucursalExistente = Sucursal.builder()
                .id(1L).nombre("Sucursal Vieja").direccion("Dirección Vieja 123")
                .build();

        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursalExistente));

        SucursalRequest request = new SucursalRequest("Sucursal Norte", "Nueva Dirección 456");
        when(sucursalRepository.existsByNombreIgnoreCaseAndIdNot("Sucursal Norte", 1L)).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> sucursalService.actualizar(request, 1L))
                .isInstanceOf(ConflictoException.class);

    }

    @Test
    void obtenerPorId_debeLanzarExcepcion_cuandoLaSucursalNoExiste() {
        when(sucursalRepository.findById(50L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sucursalService.obtenerPorId(50L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("Sucursal no encontrada con id: 50");
    }
}
