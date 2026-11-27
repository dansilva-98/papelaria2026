package com.curso.papelaria.api.mapper;

import com.curso.papelaria.api.dto.ItemVendaResponse;
import com.curso.papelaria.api.dto.VendaResponse;
import com.curso.papelaria.api.dto.VendaResumoResponse;
import com.curso.papelaria.domain.ItemVenda;
import com.curso.papelaria.domain.Venda;
import org.springframework.stereotype.Component;

@Component
public class VendaMapper {
    public VendaResponse toResponse(Venda venda) {
        return new VendaResponse(venda.getId(), venda.getCliente().getId(), venda.getCliente().getPessoa().getNome(),
                venda.getVendedor().getId(), venda.getVendedor().getPessoa().getNome(), venda.getDataVenda(),
                venda.getStatus(), venda.getItens().stream().map(this::toItemResponse).toList(), venda.calcularTotal());
    }

    public VendaResumoResponse toResumo(Venda venda) {
        return new VendaResumoResponse(venda.getId(), venda.getCliente().getId(),
                venda.getCliente().getPessoa().getNome(), venda.getVendedor().getId(),
                venda.getVendedor().getPessoa().getNome(), venda.getDataVenda(), venda.getStatus());
    }

    private ItemVendaResponse toItemResponse(ItemVenda item) {
        return new ItemVendaResponse(item.getId(), item.getMaterial().getId(), item.getMaterial().getDescricao(),
                item.getQuantidade(), item.getPrecoUnitario(), item.calcularSubtotal());
    }
}
