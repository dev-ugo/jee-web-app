#!/usr/bin/env bash
# Reads .env as plain key-value data, never executing it as shell code.
load_database_env() {
  [[ -f .env ]] || return 0
  if [[ -L .env || ! -O .env ]]; then
    echo '.env must be a regular file owned by your user.' >&2
    return 1
  fi
  chmod 600 .env || return 1
  local line key value quote
  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line%$'\r'}"
    [[ "$line" =~ ^[[:space:]]*(#|$) ]] && continue
    if [[ ! "$line" =~ ^(DB_URL|DB_USER|DB_PASSWORD|DB_ROOT_PASSWORD|APP_PROFILE|COOKIE_SECURE|APP_PORT|APP_BIND_ADDRESS|ADMIN_INITIAL_PASSWORD|USER_INITIAL_PASSWORD)=(.*)$ ]]; then
      echo 'Invalid .env line: only keys documented in .env.example are allowed.' >&2
      return 1
    fi
    key="${BASH_REMATCH[1]}"
    value="${BASH_REMATCH[2]}"
    quote="${value:0:1}"
    if [[ "$quote" == "'" || "$quote" == '"' ]]; then
      if [[ ${#value} -lt 2 || "${value: -1}" != "$quote" ]]; then
        echo 'Invalid .env value: unclosed quote.' >&2
        return 1
      fi
      value="${value:1:${#value}-2}"
    fi
    # Existing environment variables take precedence, matching Docker Compose behavior.
    if [[ ! -v "$key" ]]; then
      printf -v "$key" '%s' "$value"
      export "$key"
    fi
  done < .env
}
