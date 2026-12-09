# Terminal SOAP request examples

This directory contains ready-to-use XML payloads. Every request extends `TerminalProcessRequestType`
(`DeviceInformation` first) and has its own root element and response:

- `reject-request.xml` (`RejectRequest` / `RejectResponse`)
- `return-request.xml` (`ReturnRequest` / `ReturnResponse`)
- `missed-request.xml` (`MissedRequest` / `MissedResponse`)
- `pallet-scan-request.xml`, `pallet-unload-request.xml`

and for `CollectRequest` (shipments collected from a client by a courier):

- `collect-request.xml`

## Generate JAXB classes from XSD

Run from repository root:

```bash
mvn -pl LogisticsOrchestrator/LogisticsOrchestratorApi -am generate-sources
```

Generated classes will be available in:

`LogisticsOrchestrator/LogisticsOrchestratorApi/target/generated-sources/jaxb/com/warehouse/terminal/jaxb`
