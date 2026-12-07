# shoplab-gateway

Puerta única de la API de ShopLab Helpdesk. Reenvía cada prefijo a su servicio; mover un prefijo o dar de alta un
servicio solo cambia configuración (patrón *strangler fig*, LAB-107). Spring Cloud Gateway sobre WebFlux, sin estado.

La especificación, el plan y los contratos están en `shoplab-helpdesk/specs/LAB-107-strangler-gateway/`.

## Rutas

| Nombre | Prefijo | Destino por defecto |
|---|---|---|
| `chat` | `/api/chat` | `http://localhost:8083` (chat-service) |
| `documents` | `/api/documents` | `http://localhost:8082` (retrieval-service) |
| `knowledge` | `/api/knowledge` | `http://localhost:8082` (retrieval-service) |
| `eval` | `/api/eval` | `http://localhost:8084` (eval-service) |
| `assistant` | `/api/assistant` | `http://localhost:8083` (chat-service) |

Los destinos por defecto son los puertos del compose local de `shoplab-helpdesk`; cada despliegue define los suyos.

Coinciden la ruta exacta y sus subrutas. Lo demás responde 404. No se reescribe nada: método, ruta, consulta, cuerpo,
`Host` y credenciales llegan como los envió el cliente. Las cabeceras `Forwarded` y `X-Forwarded-*` de un remitente no
confiable se descartan.

## Configuración

| Variable | Por defecto | Efecto |
|---|---|---|
| `SHOPLAB_GATEWAY_ROUTES_<NOMBRE>_URI` | tabla anterior | destino de esa ruta; obligatorio en una ruta nueva |
| `SHOPLAB_GATEWAY_ROUTES_<NOMBRE>_PREFIX` | — | solo para una ruta nueva |
| `SHOPLAB_GATEWAY_ROUTES_<NOMBRE>_RESPONSETIMEOUT` | `120s` | espera máxima hasta las cabeceras de respuesta |
| `SERVER_PORT` | `8080` | puerto del gateway |

```bash
# Dirigir la base de conocimiento a su servicio
SHOPLAB_GATEWAY_ROUTES_DOCUMENTS_URI=http://retrieval-service:8080
SHOPLAB_GATEWAY_ROUTES_KNOWLEDGE_URI=http://retrieval-service:8080

# Dar de alta un servicio nuevo
SHOPLAB_GATEWAY_ROUTES_CATALOG_PREFIX=/api/catalog
SHOPLAB_GATEWAY_ROUTES_CATALOG_URI=http://catalog-service:8080
```

Revertir es quitar la variable. `GATEWAY_MONOLITH_URI` ya no existe. Una configuración inválida impide el arranque y nombra la ruta.

## Errores propios

| Código | HTTP | Cuándo |
|---|---|---|
| `SLHD_GATE_00001` | 404 | sin ruta |
| `SLHD_GATE_00002` | 503 | destino inalcanzable |
| `SLHD_GATE_00003` | 504 | el destino no respondió a tiempo |
| `SLHD_GATE_00004` | 500 u otro | fallo inesperado |

Los errores del destino pasan tal cual.

## Desarrollo

```bash
./mvnw verify                                              # pruebas, cobertura (80 %), Checkstyle y PMD
./mvnw spring-boot:run
```

Gestión: `/actuator/health` (con `liveness` y `readiness`), `/actuator/info`, `/actuator/prometheus`.

## Publicación

`release-please` abre el PR de versión; al fusionarlo crea el tag `vX.Y.Z`, y `release.yml` publica
`ghcr.io/leandroamariles/gateway` y actualiza `apps/gateway/overlays/dev` en `shoplab-infra`. Necesita los secretos
`RELEASE_PLEASE_TOKEN` y `DEPLOY_APP_PRIVATE_KEY` y la variable `DEPLOY_APP_ID`.
