# SYSTEM DESIGN ESTIMATION CHEAT SHEET

## CONVERSIONS & TIME

| Unit | Value | Time | Seconds |
|------|-------|------|---------|
| 1 KB | 1,000 bytes | 1 day | **100K** |
| 1 MB | 1,000 KB | 1 month | **2.5M** |
| 1 GB | 1,000 MB | 1 year | **30M** |
| 1 TB | 1,000 GB | | |

## DATA SIZES

| Item | Size | Item | Size |
|------|------|------|------|
| Text/Tweet | 100-300 bytes | Image (compressed) | 200 KB |
| User profile | 1 KB | Image (original) | 2 MB |
| URL | 100 bytes | Video (1 min HD) | 50 MB |

## FORMULAS & EXAMPLE (Twitter: 200M DAU, 2 writes/day, 200 reads/day, 300B/tweet)

| What | Formula | Example Calculation | Result |
|------|---------|---------------------|--------|
| **QPS** | (DAU × Requests/user/day) ÷ 100K | (200M × 2) ÷ 100K | 4K |
| **Read QPS** | (DAU × Reads/user/day) ÷ 100K | (200M × 200) ÷ 100K | 400K |
| **Peak QPS** | QPS × 3 | 400K × 3 | 1.2M |
| **Storage/day** | DAU × Items/user/day × Size/item | 200M × 2 × 300B | 120 GB |
| **Storage/5yr** | Daily × 365 × 5 | 120GB × 365 × 5 | 220 TB |
| **Bandwidth** | QPS × Response Size | 400K × 300B | 120 MB/s |
| **Cache** | 20% of Storage OR Active Users × Data/user | 220TB × 0.2 | 44 TB |

## DEFAULTS (if not specified)

| Assumption | Value |
|------------|-------|
| Requests/user/day | 20-50 |
| Read:Write | 100:1 |
| Peak multiplier | 3x |
| Retention | 5 years |

**TIPS:** Round aggressively • State assumptions • Always calculate peak • Use 100K not 86,400