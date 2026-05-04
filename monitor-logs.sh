#!/bin/bash

# Script para monitorar logs centralizados do Help-Pet Gateway
# Uso: ./monitor-logs.sh [filtro]
# Exemplo: ./monitor-logs.sh "custom-correlation-123"

set -e

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para exibir banner
show_banner() {
    echo -e "${BLUE}"
    echo "╔════════════════════════════════════════════════════╗"
    echo "║   Help-Pet Gateway - Log Monitor                   ║"
    echo "║   Monitoramento de Logs Centralizados              ║"
    echo "╚════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

# Função para listar possíveis localizações de logs
find_logs() {
    echo -e "${YELLOW}[*] Procurando arquivo de logs...${NC}"

    # Procurar em localizações comuns
    local log_locations=(
        "logs/application.log"
        "target/logs/application.log"
        "/tmp/application.log"
        ".logs/application.log"
        "/var/log/help-pet-gateway/application.log"
    )

    for location in "${log_locations[@]}"; do
        if [ -f "$location" ]; then
            echo -e "${GREEN}✓ Log encontrado: $location${NC}"
            echo "$location"
            return 0
        fi
    done

    # Se não encontrar arquivo, tenta with docker
    if command -v docker &> /dev/null; then
        echo -e "${YELLOW}[*] Tentando encontrar container...${NC}"
        if docker ps | grep -q "gateway"; then
            echo -e "${GREEN}✓ Container encontrado${NC}"
            return 0
        fi
    fi

    echo -e "${RED}✗ Arquivo de logs não encontrado${NC}"
    return 1
}

# Função para monitorar logs com filtro
monitor_logs() {
    local log_file="$1"
    local filter="$2"

    if [ -z "$filter" ]; then
        echo -e "${BLUE}[*] Monitorando todos os logs...${NC}"
        tail -f "$log_file"
    else
        echo -e "${BLUE}[*] Monitorando logs com filtro: ${YELLOW}$filter${NC}"
        tail -f "$log_file" | grep --color=always -E "(^|\s)$filter(\s|$)|.*"
    fi
}

# Função para mostrar estatísticas
show_stats() {
    local log_file="$1"

    if [ ! -f "$log_file" ]; then
        return
    fi

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}📊 Estatísticas de Logs${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════${NC}\n"

    echo -e "${GREEN}Total de linhas:${NC}"
    wc -l < "$log_file"

    echo -e "\n${GREEN}Distribuição por Nível de Log:${NC}"
    echo -n "  ERROR: "
    grep -c "ERROR" "$log_file" || echo "0"
    echo -n "  WARN:  "
    grep -c "WARN" "$log_file" || echo "0"
    echo -n "  INFO:  "
    grep -c "INFO" "$log_file" || echo "0"
    echo -n "  DEBUG: "
    grep -c "DEBUG" "$log_file" || echo "0"

    echo -e "\n${GREEN}RequestIds únicos:${NC}"
    grep -o "ID: [a-f0-9-]*" "$log_file" | sort -u | wc -l || echo "0"

    echo -e "\n${GREEN}CorrelationIds únicos:${NC}"
    grep -o "correlationId.*" "$log_file" | sort -u | wc -l || echo "0"

    echo -e "\n${GREEN}Status HTTP mais comuns:${NC}"
    grep -o "Status: [0-9]*" "$log_file" | sort | uniq -c | sort -rn | head -5 || true

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}\n"
}

# Função para análise de RequestId
analyze_request_id() {
    local log_file="$1"
    local request_id="$2"

    if [ -z "$request_id" ]; then
        echo -e "${YELLOW}[*] Digite um RequestId para analisar:${NC}"
        read -p "RequestId: " request_id
    fi

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}🔍 Análise do RequestId: ${YELLOW}$request_id${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════${NC}\n"

    if grep -q "ID: $request_id" "$log_file"; then
        echo -e "${GREEN}✓ RequestId encontrado${NC}\n"
        grep "ID: $request_id" "$log_file" | head -20
    else
        echo -e "${RED}✗ RequestId não encontrado${NC}"
    fi

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}\n"
}

# Função para mostrar últimos erros
show_recent_errors() {
    local log_file="$1"
    local count="${2:-10}"

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}⚠️  Últimos ${RED}${count}${BLUE} Erros${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════${NC}\n"

    grep "ERROR" "$log_file" | tail -n "$count"

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}\n"
}

# Função para buscar por CorrelationId
search_correlation_id() {
    local log_file="$1"
    local correlation_id="$2"

    if [ -z "$correlation_id" ]; then
        echo -e "${YELLOW}[*] Digite um CorrelationId para buscar:${NC}"
        read -p "CorrelationId: " correlation_id
    fi

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}🔗 Buscando CorrelationId: ${YELLOW}$correlation_id${NC}"
    echo -e "${BLUE}════════════════════════════════════════════════════${NC}\n"

    if grep -q "$correlation_id" "$log_file"; then
        echo -e "${GREEN}✓ Correlação encontrada${NC}\n"
        grep "$correlation_id" "$log_file"
    else
        echo -e "${RED}✗ Correlação não encontrada${NC}"
    fi

    echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}\n"
}

# Função para mostrar menu interativo
show_menu() {
    local log_file="$1"

    while true; do
        echo -e "\n${BLUE}════════════════════════════════════════════════════${NC}"
        echo -e "${BLUE}Menu de Opções${NC}"
        echo -e "${BLUE}════════════════════════════════════════════════════${NC}"
        echo "1) Monitorar todos os logs (tempo real)"
        echo "2) Mostrar estatísticas"
        echo "3) Analisar RequestId específico"
        echo "4) Buscar CorrelationId"
        echo "5) Ver últimos erros"
        echo "6) Monitorar com filtro customizado"
        echo "7) Exportar logs para arquivo"
        echo "8) Sair"
        echo -e "${BLUE}════════════════════════════════════════════════════${NC}"

        read -p "Escolha uma opção (1-8): " choice

        case $choice in
            1)
                echo -e "${YELLOW}Pressione Ctrl+C para parar${NC}"
                monitor_logs "$log_file"
                ;;
            2)
                show_stats "$log_file"
                ;;
            3)
                read -p "Digite o RequestId: " request_id
                analyze_request_id "$log_file" "$request_id"
                ;;
            4)
                read -p "Digite o CorrelationId: " correlation_id
                search_correlation_id "$log_file" "$correlation_id"
                ;;
            5)
                read -p "Quantos erros deseja ver? (padrão 10): " count
                count=${count:-10}
                show_recent_errors "$log_file" "$count"
                ;;
            6)
                read -p "Digite o filtro (regex): " filter
                echo -e "${YELLOW}Pressione Ctrl+C para parar${NC}"
                monitor_logs "$log_file" "$filter"
                ;;
            7)
                local export_file="logs_export_$(date +%Y%m%d_%H%M%S).log"
                cp "$log_file" "$export_file"
                echo -e "${GREEN}✓ Logs exportados para: $export_file${NC}"
                ;;
            8)
                echo -e "${BLUE}Até logo!${NC}"
                exit 0
                ;;
            *)
                echo -e "${RED}Opção inválida!${NC}"
                ;;
        esac
    done
}

# Main
main() {
    show_banner

    local log_file=$(find_logs)

    if [ -z "$log_file" ]; then
        echo -e "${RED}[!] Erro: Não foi possível encontrar o arquivo de logs${NC}"
        echo -e "${YELLOW}[*] Configure a variável LOG_FILE manualmente:${NC}"
        echo "    export LOG_FILE=/caminho/para/seu/application.log"
        exit 1
    fi

    # Se passou um argumento, usa como filtro
    if [ -n "$1" ]; then
        monitor_logs "$log_file" "$1"
    else
        # Caso contrário, mostra menu interativo
        show_menu "$log_file"
    fi
}

# Executar main
main "$@"

