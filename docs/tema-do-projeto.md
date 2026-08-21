# Tema do projeto

## Identificação

- Nome do projeto: papelaria2026
- Tema: controle de materiais de uma papelaria
- Objetivo em uma frase: cadastrar e controlar os materiais disponíveis em uma papelaria.

## Entidade de classificação

- Nome no singular: CategoriaMaterial
- Nome no plural: CategoriasMaterial
- Exemplo 1: Cadernos
- Exemplo 2: Canetas

## Entidade principal

- Nome no singular: Material
- Nome no plural: Materiais
- Código único: código do produto
- Descrição: nome do material
- Medida quantitativa: quantidade em estoque
- Valor monetário: preço unitário
- Data relevante: data de cadastro
- Status: ativo ou inativo

## Relacionamento

- Uma categoria pode possuir vários materiais.
- Cada material pertence a uma categoria.

## Três exemplos de registros

1. Caderno universitário — código CAD001 — 20 unidades — R$ 25,00 — categoria Cadernos.
2. Caneta azul — código CAN001 — 50 unidades — R$ 3,50 — categoria Canetas.
3. Papel sulfite A4 — código PAP001 — 15 unidades — R$ 32,00 — categoria Papéis.