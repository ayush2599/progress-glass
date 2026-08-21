# Google Sheet schema

The sheet must be accessible without sign-in. Progress Glass reads it over HTTPS as CSV and never writes to it.

Create two tabs named `STATUS` and `MESSAGES` (tab names are configurable internally for a future setup UI).

## STATUS

Use `key,value` rows. `current_level` is required and must be an integer from 1 to 7. Optional keys are `progress_value`, `progress_label`, `note`, and `updated_at` (ISO-8601 UTC timestamp).

## MESSAGES

Required columns are `id`, `level`, and `text`; their order does not matter. Optional columns are `tone`, `weight` (default `1`, minimum `1`), and `enabled` (default `TRUE`). IDs must be unique. Values in `enabled` accept `TRUE` or `FALSE`, case-insensitively.
