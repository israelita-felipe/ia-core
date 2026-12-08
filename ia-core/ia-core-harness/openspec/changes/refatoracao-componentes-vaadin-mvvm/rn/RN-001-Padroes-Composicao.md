# RN-001: Padrões de composição obrigatórios

Componentes reutilizáveis devem encapsular API adequadamente e seguir diretrizes de comunicação.

## Diretrizes
- **Composite**: Usar para componentes reutilizáveis que encapsulam estrutura/estilo
- **Herança**: Usar apenas quando há especialização clara e Template Method
- **CustomField**: Manter para campos compostos integrados ao Binder
- **Comunicação**: setters (down), eventos/callbacks (up), evitar acoplamento direto
- **SRP**: Classes focadas, extrair gerenciadores quando >400 linhas
- **ISP**: Interfaces pequenas e específicas
- **Estilos**: Preferir addClassName() + CSS com variáveis Lumo
