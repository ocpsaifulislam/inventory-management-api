# Inventory Management API Curl Requests

Base URL:

```bash
BASE_URL=http://localhost:8080
PRODUCT_ID=1
```

## 1. Create Product

```bash
curl -X POST "$BASE_URL/api/products" \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "PEN-001",
    "name": "Ball Pen",
    "description": "Blue ink ball pen"
  }'
```

PowerShell:

```powershell
curl.exe -X POST "http://localhost:8080/api/products" `
  -H "Content-Type: application/json" `
  -d "{`"sku`":`"PEN-001`",`"name`":`"Ball Pen`",`"description`":`"Blue ink ball pen`"}"
```

## 2. Get All Products

```bash
curl "$BASE_URL/api/products"
```

PowerShell:

```powershell
curl.exe "http://localhost:8080/api/products"
```

## 3. Get Single Product

```bash
curl "$BASE_URL/api/products/$PRODUCT_ID"
```

PowerShell:

```powershell
curl.exe "http://localhost:8080/api/products/1"
```

## 4. Stock In

```bash
curl -X POST "$BASE_URL/api/products/$PRODUCT_ID/stock-in" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 100,
    "remarks": "Opening purchase"
  }'
```

PowerShell:

```powershell
curl.exe -X POST "http://localhost:8080/api/products/1/stock-in" `
  -H "Content-Type: application/json" `
  -d "{`"quantity`":100,`"remarks`":`"Opening purchase`"}"
```

## 5. Stock Out

```bash
curl -X POST "$BASE_URL/api/products/$PRODUCT_ID/stock-out" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 5,
    "remarks": "Sold to customer"
  }'
```

PowerShell:

```powershell
curl.exe -X POST "http://localhost:8080/api/products/1/stock-out" `
  -H "Content-Type: application/json" `
  -d "{`"quantity`":5,`"remarks`":`"Sold to customer`"}"
```

## 6. Get Current Stock

```bash
curl "$BASE_URL/api/products/$PRODUCT_ID/stock"
```

PowerShell:

```powershell
curl.exe "http://localhost:8080/api/products/1/stock"
```

## 7. Get Stock Movement History

```bash
curl "$BASE_URL/api/products/$PRODUCT_ID/stock-movements"
```

PowerShell:

```powershell
curl.exe "http://localhost:8080/api/products/1/stock-movements"
```

## 8. Validation Error Test

Quantity must be greater than zero.

```bash
curl -X POST "$BASE_URL/api/products/$PRODUCT_ID/stock-in" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 0,
    "remarks": "Invalid quantity test"
  }'
```

PowerShell:

```powershell
curl.exe -X POST "http://localhost:8080/api/products/1/stock-in" `
  -H "Content-Type: application/json" `
  -d "{`"quantity`":0,`"remarks`":`"Invalid quantity test`"}"
```

## 9. Insufficient Stock Error Test

```bash
curl -X POST "$BASE_URL/api/products/$PRODUCT_ID/stock-out" \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 999999,
    "remarks": "Insufficient stock test"
  }'
```

PowerShell:

```powershell
curl.exe -X POST "http://localhost:8080/api/products/1/stock-out" `
  -H "Content-Type: application/json" `
  -d "{`"quantity`":999999,`"remarks`":`"Insufficient stock test`"}"
```
