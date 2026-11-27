# GSO TUNNEL

Aplicativo Android inicial para estabelecer túneis WireGuard usando a biblioteca oficial WireGuard Android.

## Estado atual
Este repositório contém um protótipo inicial. Ele ainda não inclui servidor VPN, provisionamento de usuários, geração/gestão de chaves ou testes de vazamento. Sem uma configuração WireGuard válida apontando para um servidor autorizado e ativo, não haverá conexão funcional.

## Compilar
O GitHub Actions compila o APK de depuração a cada push na branch main. O arquivo gerado fica nos artefatos da execução.

## Segurança
- Nunca publique sua chave privada, arquivo de configuração pessoal ou credenciais.
- Use apenas servidores e redes que você tem autorização para acessar.
- Uma VPN criptografa o tráfego até o servidor; ela não cria franquia de dados móveis nem torna a internet móvel gratuita.
- Não prometa anonimato absoluto. DNS, roteamento, logs e política de privacidade precisam ser auditados antes de qualquer lançamento público.

## Próximas etapas
1. Confirmar build no CI e corrigir incompatibilidades.
2. Provisionar um gateway WireGuard próprio e autorizado.
3. Implementar geração local de chaves e provisionamento seguro.
4. Adicionar política de privacidade, proteção contra vazamentos e testes em dispositivos reais.
