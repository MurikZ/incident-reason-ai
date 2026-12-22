package com.example.incidentreasonai.client;

import org.springframework.stereotype.Component;

/**
 * Пример client-layer: справочник оборудования.
 * В реальной системе ходил бы во внешний API, здесь — заглушка.
 */
@Component
public class EquipmentCatalogClient {

    public String findEquipmentName(String equipmentId) {
        return "Оборудование " + equipmentId;
    }
}