# Data Source for Austria (E-Control)

## Overview

The E-Control data source integrates the EDDIE Implicit Flexibility Tariff Information Framework with the Austrian [E-Control](https://www.e-control.at/) service.

It implements the framework interfaces required to expose tariff information and provider-specific discovery operations.

## Configuration

| Property                            | Purpose                                        | Required                    |
|-------------------------------------|------------------------------------------------|-----------------------------|
| `data-source.at.e-control.enabled`  | Enables or disables the E-Control integration. | Yes                         |
| `data-source.at.e-control.base-url` | Base URL of the E-Control service.             | Yes when enabled            |
| `data-source.at.e-control.username` | Username used for provider authentication.     | As required by the provider |
| `data-source.at.e-control.password` | Password used for provider authentication.     | As required by the provider |

## Tariff Discovery

The E-Control implementation provides a step-by-step discovery workflow that allows a client to identify a suitable electricity or gas product and retrieve its tariff information.

The workflow consists of the following steps:

1. Discover available grid operators.
2. Discover brands associated with a selected grid operator (optional).
3. Discover products for the selected grid operator and brand (optional).
4. Retrieve the requested tariff information based on the grid operator and energy type.

The discovery process uses country-specific endpoints. For Austria, the following endpoints are supported for tariff discovery in addition to `/countries/AT/tariffs`.

| Method | Endpoint                                         | Description             |
|--------|--------------------------------------------------|-------------------------|
| GET    | `/countries/AT/tariffs/discovery`                | Start tariff discovery  |
| POST   | `/countries/AT/tariffs/discovery/grid-operators` | Discover grid operators |
| POST   | `/countries/AT/tariffs/discovery/brands`         | Discover brands         |
| POST   | `/countries/AT/tariffs/discovery/products`       | Discover products       |

### Step 1: Discover grid operators

**Endpoint:** `POST /countries/AT/tariffs/discovery/grid-operators`

The client starts the discovery process by submitting a grid-operator discovery request.

The request body must follow the schema defined by the E-Control implementation's grid-operator query type. The server processes the request through the E-Control data source and returns the available grid operators.

The response provides the information the client needs to select a grid operator before proceeding to the brand discovery step.

**Example request**

The following example illustrates the structure of the HTTP request. Replace the request body with the fields required by the actual grid-operator query schema.

```http
POST /countries/AT/tariffs/discovery/grid-operators HTTP/1.1
Content-Type: application/json
```

```json
{
  "zipCode": "4040",
  "energyType": "POWER"
}
```

**Example response**

<details>
<summary>🔍 Click to expand JSON response</summary>

```json
{
  "_embedded": {
    "gridOperatorList": [
      {
        "_links": {
          "brands": {
            "href": "http://localhost:8080/countries/AT/tariffs/brands"
          }
        },
        "assignType": "AUTO",
        "brandBusiness": 2951,
        "brandHome": 2951,
        "energyType": "POWER",
        "gridAreaId": 301,
        "id": 14951,
        "name": "LINZ NETZ GmbH",
        "status": "ACTIVE",
        "version": 0,
        "zipCode": "4040",
        "zipCodesCount": 0,
        "_templates": {
          "brands": {
            "method": "POST",
            "properties": [
              {
                "name": "customerGroup",
                "options": {
                  "inline": [
                    "HOME",
                    "BUSINESS",
                    "HOME_BUSINESS"
                  ]
                },
                "required": true
              },
              {
                "name": "energyType",
                "options": {
                  "inline": [
                    "POWER",
                    "GAS"
                  ]
                },
                "required": true
              },
              {
                "name": "gridOperatorId",
                "required": true,
                "type": "number"
              }
            ],
            "target": "http://localhost:8080/countries/AT/tariffs/brands"
          }
        }
      }
    ]
  }
}
```

</details>

Each returned grid operator should be presented with its identifying information and any additional attributes provided by the implementation.

The client uses the selected grid operator in the next discovery request.

### Step 2: Discover brands (optional)

**Endpoint:** `POST /countries/AT/tariffs/discovery/brands`

After selecting a grid operator, the client submits a brand discovery request.

The request includes the selection from the previous step, using the identifier and field names defined by the E-Control `BrandSearch` query type.

The server returns the brands available for the selected grid operator. The client can then choose a brand and continue to product discovery.

**Example request**

```http
POST /countries/AT/tariffs/discovery/brands HTTP/1.1
Content-Type: application/json
```

```json
{
  "gridOperatorId": 14951,
  "energyType": "POWER",
  "customerGroup": "HOME"
}
```

**Example response**

<details>
<summary>🔍 Click to expand JSON response</summary>

```json
{
  "_links": {
    "products": {
      "href": "http://localhost:8080/countries/AT/tariffs/products"
    }
  },
  "brandData": [
    {
      "gas": false,
      "id": 7651,
      "name": "AAE Naturstrom Vertrieb GmbH",
      "power": true
    },
    ...
  ],
  "defaultId": 2951,
  "_templates": {
    "products": {
      "method": "POST",
      "properties": [
        {
          "name": "brandId",
          "type": "number"
        },
        {
          "name": "comparisonOptions"
        },
        {
          "name": "customerGroup",
          "options": {
            "inline": [
              "HOME",
              "BUSINESS",
              "HOME_BUSINESS"
            ]
          },
          "required": true
        },
        {
          "name": "energyType",
          "options": {
            "inline": [
              "POWER",
              "GAS"
            ]
          },
          "required": true
        },
        {
          "name": "feedInRequestOptions"
        },
        {
          "name": "firstMeterOptions",
          "required": true
        },
        {
          "name": "gridAreaId",
          "required": true,
          "type": "number"
        },
        {
          "name": "gridOperatorId",
          "required": true,
          "type": "number"
        },
        {
          "name": "includeFeedInOptions"
        },
        {
          "name": "includeSwitchingDiscounts"
        },
        {
          "name": "membership",
          "type": "number"
        },
        {
          "name": "moveHome"
        },
        {
          "name": "priceView",
          "options": {
            "inline": [
              "EUR_PER_YEAR",
              "CENT_PER_YEAR",
              "ENERGY_PRICE",
              "SPOT_MARKET_MARGIN",
              "SPOT_MARKET_BREAKDOWN"
            ]
          }
        },
        {
          "name": "rateRequestDate",
          "type": "date"
        },
        {
          "name": "rcSearchMode",
          "options": {
            "inline": [
              "STANDARD",
              "PREVIEW",
              "EVALUATION",
              "WIDGET"
            ]
          }
        },
        {
          "name": "referencePeriod",
          "options": {
            "inline": [
              "ONE_YEAR",
              "TWO_YEARS",
              "THREE_YEARS"
            ]
          }
        },
        {
          "name": "requirements"
        },
        {
          "name": "secondMeterOptions"
        },
        {
          "name": "smartMeter"
        },
        {
          "name": "supplierId",
          "type": "number"
        },
        {
          "name": "zipCode",
          "required": true,
          "type": "number"
        }
      ],
      "target": "http://localhost:8080/countries/AT/tariffs/products"
    }
  }
}
```

</details>

The client should retain the selected brand's identifier and provide it, together with the relevant grid-operator selection, when discovering products.

The exact field names and response structure depend on the E-Control query and response types used by the implementation.

### Step 3: Discover products (optional)

**Endpoint:** `POST /countries/AT/tariffs/discovery/products`

The client submits a product discovery request using the selected grid operator and brand, together with the other criteria required by the product query.

**Example request**

```http
POST /countries/AT/tariffs/discovery/products HTTP/1.1
Content-Type: application/json
```

```json
{
  "zipCode": 4040,
  "gridOperatorId": 14951,
  "gridAreaId": 301,
  "energyType": "POWER",
  "customerGroup": "HOME",
  "brandId": 7651,
  "firstMeterOptions": {
    "standardConsumption": 5000
  }
}
```

**Example response**

<details>
<summary>🔍 Click to expand JSON response</summary>

```json
{
  "_links": {
    "tariff-information": {
      "href": "http://localhost:8080/countries/AT/tariffs"
    }
  },
  "defaultId": 1096623,
  "productData": [
    {
      "mainAssociationId": 23439,
      "mainId": 1096623,
      "name": "AAE Naturstrom",
      "productValidityFrom": 1654120800000,
      "regularCustomersFrom": 1654120800000
    },
    ...
  ],
  "_templates": {
    "gas": {
      "method": "POST",
      "properties": [
        {
          "name": "comparisonOptions"
        },
        {
          "name": "customerGroup",
          "options": {
            "inline": [
              "HOME",
              "BUSINESS",
              "HOME_BUSINESS"
            ]
          },
          "required": true
        },
        {
          "name": "energyType",
          "options": {
            "inline": [
              "POWER",
              "GAS"
            ]
          },
          "required": true
        },
        {
          "name": "gasRequestOptions",
          "required": true
        },
        {
          "name": "gridAreaId",
          "required": true,
          "type": "number"
        },
        {
          "name": "gridOperatorId",
          "required": true,
          "type": "number"
        },
        {
          "name": "includeSwitchingDiscounts"
        },
        {
          "name": "membership",
          "type": "number"
        },
        {
          "name": "moveHome"
        },
        {
          "name": "priceView",
          "options": {
            "inline": [
              "EUR_PER_YEAR",
              "CENT_PER_YEAR",
              "ENERGY_PRICE",
              "SPOT_MARKET_MARGIN",
              "SPOT_MARKET_BREAKDOWN"
            ]
          }
        },
        {
          "name": "rateRequestDate",
          "type": "date"
        },
        {
          "name": "rcSearchMode",
          "options": {
            "inline": [
              "STANDARD",
              "PREVIEW",
              "EVALUATION",
              "WIDGET"
            ]
          }
        },
        {
          "name": "referencePeriod",
          "options": {
            "inline": [
              "ONE_YEAR",
              "TWO_YEARS",
              "THREE_YEARS"
            ]
          }
        },
        {
          "name": "requirements"
        },
        {
          "name": "supplierId",
          "type": "number"
        },
        {
          "name": "zipCode",
          "required": true,
          "type": "number"
        }
      ]
    },
    "power": {
      "method": "POST",
      "properties": [
        {
          "name": "comparisonOptions"
        },
        {
          "name": "customerGroup",
          "options": {
            "inline": [
              "HOME",
              "BUSINESS",
              "HOME_BUSINESS"
            ]
          },
          "required": true
        },
        {
          "name": "energyType",
          "options": {
            "inline": [
              "POWER",
              "GAS"
            ]
          },
          "required": true
        },
        {
          "name": "feedInRequestOptions"
        },
        {
          "name": "firstMeterOptions",
          "required": true
        },
        {
          "name": "gridAreaId",
          "required": true,
          "type": "number"
        },
        {
          "name": "gridOperatorId",
          "required": true,
          "type": "number"
        },
        {
          "name": "includeFeedInOptions"
        },
        {
          "name": "includeSwitchingDiscounts"
        },
        {
          "name": "membership",
          "type": "number"
        },
        {
          "name": "moveHome"
        },
        {
          "name": "priceView",
          "options": {
            "inline": [
              "EUR_PER_YEAR",
              "CENT_PER_YEAR",
              "ENERGY_PRICE",
              "SPOT_MARKET_MARGIN",
              "SPOT_MARKET_BREAKDOWN"
            ]
          }
        },
        {
          "name": "rateRequestDate",
          "type": "date"
        },
        {
          "name": "rcSearchMode",
          "options": {
            "inline": [
              "STANDARD",
              "PREVIEW",
              "EVALUATION",
              "WIDGET"
            ]
          }
        },
        {
          "name": "referencePeriod",
          "options": {
            "inline": [
              "ONE_YEAR",
              "TWO_YEARS",
              "THREE_YEARS"
            ]
          }
        },
        {
          "name": "requirements"
        },
        {
          "name": "secondMeterOptions"
        },
        {
          "name": "supplierId",
          "type": "number"
        },
        {
          "name": "zipCode",
          "required": true,
          "type": "number"
        }
      ]
    }
  }
}
```

</details>

The result can be used to get tariffs compared to a specific product.
This can be done by selecting a product identifier for the next step.

## Tariff Query

**Endpoint:** `POST /countries/AT/tariffs`

Finally, the client submits an `EControlTariffQuery` to request the desired tariff information.

There are two query templates:

| Query   | Description                              |
|---------|------------------------------------------|
| `power` | Retrieve gas tariff information.         |
| `gas`   | Retrieve electricity tariff information. |

### Gas Query Template

| Property                    | Type                                                   | Required |
|-----------------------------|--------------------------------------------------------|----------|
| `comparisonOptions`         | Object                                                 | No       |
| `customerGroup`             | Enum (see [Shared Enumerations](#shared-enumerations)) | Yes      |
| `energyType`                | Enum (see [Shared Enumerations](#shared-enumerations)) | Yes      |
| `gasRequestOptions`         | Object                                                 | Yes      |
| `gridAreaId`                | Number                                                 | Yes      |
| `gridOperatorId`            | Number                                                 | Yes      |
| `includeSwitchingDiscounts` | Boolean                                                | No       |
| `membership`                | Number                                                 | No       |
| `moveHome`                  | Boolean                                                | No       |
| `priceView`                 | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `rateRequestDate`           | Date                                                   | No       |
| `rcSearchMode`              | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `referencePeriod`           | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `requirements`              | Object                                                 | No       |
| `supplierId`                | Number                                                 | No       |
| `zipCode`                   | Number                                                 | Yes      |

### Power Query Template

| Property                    | Type                                                   | Required |
|-----------------------------|--------------------------------------------------------|----------|
| `comparisonOptions`         | Object                                                 | No       |
| `customerGroup`             | Enum (see [Shared Enumerations](#shared-enumerations)) | Yes      |
| `energyType`                | Enum (see [Shared Enumerations](#shared-enumerations)) | Yes      |
| `feedInRequestOptions`      | Object                                                 | No       |
| `firstMeterOptions`         | Object                                                 | Yes      |
| `gridAreaId`                | Number                                                 | Yes      |
| `gridOperatorId`            | Number                                                 | Yes      |
| `includeFeedInOptions`      | Boolean                                                | No       |
| `includeSwitchingDiscounts` | Boolean                                                | No       |
| `membership`                | Number                                                 | No       |
| `moveHome`                  | Boolean                                                | No       |
| `priceView`                 | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `rateRequestDate`           | Date                                                   | No       |
| `rcSearchMode`              | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `referencePeriod`           | Enum (see [Shared Enumerations](#shared-enumerations)) | No       |
| `requirements`              | Object                                                 | No       |
| `secondMeterOptions`        | Object                                                 | No       |
| `supplierId`                | Number                                                 | No       |
| `zipCode`                   | Number                                                 | Yes      |

### Shared Enumerations

The following enumeration values are available in both query templates:

| Property          | Allowed values                                                                                 |
|-------------------|------------------------------------------------------------------------------------------------|
| `customerGroup`   | `HOME`, `BUSINESS`, `HOME_BUSINESS`                                                            |
| `energyType`      | `POWER`, `GAS`                                                                                 |
| `priceView`       | `EUR_PER_YEAR`, `CENT_PER_YEAR`, `ENERGY_PRICE`, `SPOT_MARKET_MARGIN`, `SPOT_MARKET_BREAKDOWN` |
| `rcSearchMode`    | `STANDARD`, `PREVIEW`, `EVALUATION`, `WIDGET`                                                  |
| `referencePeriod` | `ONE_YEAR`, `TWO_YEARS`, `THREE_YEARS`                                                         |

The returned result depends on the selected energy type and the corresponding E-Control API response.

**Example request**

```json
{
  "customerGroup": "HOME",
  "energyType": "POWER",
  "zipCode": 4040,
  "gridOperatorId": 14951,
  "gridAreaId": 301,
  "moveHome": false,
  "includeSwitchingDiscounts": true,
  "firstMeterOptions": {
    "standardConsumption": 1,
    "smartMeterRequestOptions": {
      "smartMeterSearch": false,
      "loadProfileUpload": false
    }
  },
  "comparisonOptions": {
    "brandId": "6251",
    "manualEntry": false
  },
  "priceView": "EUR_PER_YEAR",
  "referencePeriod": "ONE_YEAR",
  "searchPriceModel": "CLASSIC"
}
```

**Example response**

<details>
<summary>🔍 Click to expand JSON response</summary>

```json
{
  "gridOperatorName": "LINZ NETZ GmbH",
  "maxSaving": null,
  "annualRateRange": {
    "from": 15083.11,
    "to": 25644.45
  },
  "rateProductsRequest": {
    "rateRequestDate": null,
    "supplierId": null,
    "rcSearchMode": null,
    "customerGroup": "HOME",
    "energyType": "POWER",
    "zipCode": 4040,
    "gridOperatorId": 14951,
    "gridAreaId": 301,
    "includeSwitchingDiscounts": true,
    "moveHome": false,
    "requirements": [],
    "membership": null,
    "comparisonOptions": {
      "brandId": 6251,
      "mainProductId": null,
      "mainProductAssociationId": null,
      "additionalProductId": null,
      "additionalProductAssociationId": null,
      "feedInProductId": null,
      "feedInProductAssociationId": null,
      "productName": null,
      "manualEntry": false,
      "mainBaseRate": null,
      "mainEnergyRate": null
    },
    "priceView": "EUR_PER_YEAR",
    "referencePeriod": "ONE_YEAR",
    "firstMeterOptions": {
      "productType": "MAIN",
      "energyOutput": null,
      "consumptionType": "NORM_POWER_STANDARD",
      "powerConnectionType": null,
      "rateZoningType": "STANDARD",
      "standardConsumption": 1,
      "highConsumption": null,
      "lowConsumption": null,
      "summerConsumption": null,
      "winterConsumption": null,
      "summerHighConsumption": null,
      "summerLowConsumption": null,
      "winterHighConsumption": null,
      "winterLowConsumption": null,
      "loadprofile": "H0",
      "smartMeterRequestOptions": {
        "smartMeterSearch": false,
        "loadProfileId": null,
        "loadProfileName": null,
        "loadEmobilityProfileId": null,
        "loadEmobilityProfileName": null,
        "emobilityConsumption": null,
        "consumptionType": null,
        "calculatedValues": null,
        "detailedValues": null,
        "loadProfileUpload": false,
        "lastUploadDate": null,
        "rateZoningTypes": null
      }
    },
    "secondMeterOptions": null,
    "includeFeedInOptions": null,
    "feedInRequestOptions": null,
    "searchPriceModel": "CLASSIC"
  },
  "ratedProducts": [
    {
      "id": 1273014,
      "associationId": 183655,
      "productType": "MAIN",
      "productName": "nobile Local",
      "brandId": 90003,
      "brandName": "nobile",
      "annualGrossRate": 15083.10840,
      "annualSaving": 0,
      "annualRising": 0,
      "averageTotalPriceInCentKWh": 0,
      "averageEnergyPriceInCentKWh": 0,
      "baseRateWithTax": 0,
      "averageEnergyOutputRateInCentKW": 0,
      "calculatedProductEnergyCosts": {
        "energyRateNetSum": 2024.88,
        "energyRateTotal": 20.88,
        "baseRate": 2004,
        "energyOutputRate": 0,
        "discountNetSum": 0,
        "calculatedDiscount": [],
        "productFeeNetSum": 0,
        "calculatedFees": [],
        "totalNetSum": 2024.88,
        "taxRate": 0.20,
        "tax": 404.9760,
        "totalGrossSum": 2429.8560,
        "complexPrice": null
      },
      "calculatedGridCosts": {
        "gridCostsNetSum": 8262.057,
        "gridBaseRate": 5400,
        "gridUsageRate": 5.57,
        "gridLossRate": 0.487,
        "meterRateNetSum": 2856,
        "gridFeeNetSum": 2282.32,
        "calculatedFees": [
          {
            "id": 71002,
            "name": "Elektrizitätsabgabe",
            "value": 0.1,
            "appliedToEnergyRate": false,
            "proportionalRate": 0,
            "partSumsOfAppliedToTheProportionalFee": 0
          },
          {
            "id": 70052,
            "name": "Erneuerbaren-Förderbeitrag",
            "value": 380.22,
            "appliedToEnergyRate": false,
            "proportionalRate": 0,
            "partSumsOfAppliedToTheProportionalFee": 0
          },
          {
            "id": 62952,
            "name": "Erneuerbaren-Förderpauschale",
            "value": 1902,
            "appliedToEnergyRate": false,
            "proportionalRate": 0,
            "partSumsOfAppliedToTheProportionalFee": 0
          }
        ],
        "totalNetSum": 10544.377,
        "taxRate": 0.20,
        "governmentSubvention": 0,
        "tax": 2108.87540,
        "totalGrossSum": 12653.25240,
        "measurementMode": "UNMETERED"
      },
      "additionalProduct": null,
      "comparison": false,
      "contractTermInfo": {
        "priceGuaranteeType": "GUARANTEE",
        "lastDateChange": 1794351600000,
        "priceGuaranteeUntil": null,
        "priceGuaranteeMonths": 12,
        "priceAdjustment": null,
        "spotMarketPriceAdjustment": null,
        "stockExchangeIndex": null,
        "priceCap": false,
        "noMinContractTermBind": false
      },
      "changeLink": {
        "link": "https://nobile-energy.typeform.com/to/jQhevt98",
        "linkLabel": null
      },
      "productProperties": [
        {
          "type": "product",
          "version": null,
          "modifiedTs": null,
          "modifiedBy": null,
          "id": 2001,
          "propName": "SEPARATED_ACCOUNT",
          "defaultPropName": "Nur getrennte Rechnung",
          "ordering": 2,
          "adminType": null,
          "gas": false,
          "power": false,
          "tooltipName": null,
          "defaultTooltip": "Getrennte Rechnung: Bei diesem Produkt erhalten Sie für die Energiekosten eine eigene Rechnung vom Lieferanten, während Ihnen die Netzkosten direkt vom Netzbetreiber in Rechnung gestellt werden. An der behördlich festgelegten Höhe der Netzkosten ändert sich dadurch nichts.",
          "iconOrdering": 9,
          "iconData": "far fa-copy",
          "iconColor": "#0066A9",
          "spotMarketRelevant": false,
          "classicRelevant": false,
          "spotMarketFeedInRelevant": false,
          "classicFeedInRelevant": false
        },
        {
          "type": "product",
          "version": null,
          "modifiedTs": null,
          "modifiedBy": null,
          "id": 601,
          "propName": "ONLINE_PRODUCT",
          "defaultPropName": "Online - Produkt",
          "ordering": 0,
          "adminType": null,
          "gas": false,
          "power": false,
          "tooltipName": null,
          "defaultTooltip": "Für dieses Produkt müssen Sie einen Internetzugang und eine E-Mail-Adresse haben. Die Kommunikation mit dem Anbieter erfolgt ausschließlich elektronisch.",
          "iconOrdering": 14,
          "iconData": "fa fa-at",
          "iconColor": "#3798c3",
          "spotMarketRelevant": false,
          "classicRelevant": false,
          "spotMarketFeedInRelevant": false,
          "classicFeedInRelevant": false
        },
        {
          "type": "product",
          "version": null,
          "modifiedTs": null,
          "modifiedBy": null,
          "id": 701,
          "propName": "CERTIFIED_GREEN_POWER",
          "defaultPropName": "Ökostrom",
          "ordering": 3,
          "adminType": null,
          "gas": false,
          "power": false,
          "tooltipName": null,
          "defaultTooltip": "Der Lieferant gibt an, dass der Strom für dieses Produkt zu 100% aus erneuerbaren Energiequellen stammt.",
          "iconOrdering": 3,
          "iconData": "fab fa-envira",
          "iconColor": "#63aa31",
          "spotMarketRelevant": false,
          "classicRelevant": false,
          "spotMarketFeedInRelevant": false,
          "classicFeedInRelevant": false
        }
      ],
      "versionState": "ONLINE",
      "energySources": null,
      "producingCountryAustria": false,
      "rateZoningType": "STANDARD",
      "membershipId": null,
      "requirementIds": [],
      "combinationType": null,
      "supplierName": "nobile energy AT GmbH"
    },
    ...
  ]
}
```

</details>

The server then retrieves information including price details of available products and returns the result to the client.
