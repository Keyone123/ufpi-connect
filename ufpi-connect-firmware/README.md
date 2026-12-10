# UFPI Connect — Firmware (ESP32 / BLE)

Módulo reservado para o firmware dos dispositivos **ESP32** que atuarão como **beacons Bluetooth Low Energy (BLE)** nas zonas físicas do campus da UFPI.

## Responsabilidade do módulo

- Transmitir pacotes de *advertising* BLE com identificador único por zona física.
- Permitir configuração de potência de transmissão (TX Power) e intervalo de anúncio (*advertising interval*).
- Operar com baixo consumo de energia e mínimo processamento local (o mapeamento `beacon -> local -> conteúdo` é mantido no backend).

## Stack prevista

- **Hardware:** ESP32
- **Framework:** ESP-IDF (NimBLE) ou Arduino Framework

> Consulte o [README principal](../README.md) e a [documentação técnica do TCC](../docs/documentacao_tcc_smart_campus.md) para detalhes da arquitetura e dos experimentos de calibração de RSSI.
