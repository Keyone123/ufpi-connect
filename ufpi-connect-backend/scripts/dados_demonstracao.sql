-- Dados de demonstração da etapa 1 (ambiente local). Não é uma migração.
-- Uso, a partir da raiz do repositório:
--   docker compose exec -T postgres psql -U ufpi_connect -d ufpi_connect < ufpi-connect-backend/scripts/dados_demonstracao.sql
-- As vigências são relativas a now(). Se as salas de demonstração já existem, nada é inserido.
do $$
declare
    sala_a bigint;
    sala_b bigint;
    c bigint;
begin
    if exists (select 1 from locais where bloco = 'Bloco Demonstração') then
        raise notice 'Dados de demonstração já existem; nada foi inserido.';
        return;
    end if;

    insert into locais (nome, tipo, bloco, andar, descricao)
    values ('Sala 101', 'SALA', 'Bloco Demonstração', 'Térreo', 'Sala de aula')
    returning id into sala_a;
    insert into locais (nome, tipo, bloco, andar, descricao)
    values ('Sala 102', 'SALA', 'Bloco Demonstração', 'Térreo', 'Sala de aula')
    returning id into sala_b;

    insert into beacons (identificador_ble, local_id, potencia_tx, intervalo_anuncio_ms)
    values ('ufpi-demo-sala-101', sala_a, -12, 200), ('ufpi-demo-sala-102', sala_b, -12, 200);

    insert into conteudos (titulo, descricao, categoria, inicio_publicacao, fim_publicacao, visibilidade, status)
    values ('Mudança de horário da aula de Redes', 'A aula desta semana começa às 10h.', 'AVISO',
            now() - interval '1 day', now() + interval '7 days', 'PUBLICO', 'PUBLICADO')
    returning id into c;
    insert into conteudo_local values (c, sala_a);

    insert into conteudos (titulo, descricao, categoria, inicio_publicacao, fim_publicacao, visibilidade, status)
    values ('Manutenção elétrica no bloco', 'Possíveis quedas de energia na sexta-feira à tarde.', 'AVISO',
            now() - interval '2 hours', now() + interval '3 days', 'PUBLICO', 'PUBLICADO')
    returning id into c;
    insert into conteudo_local values (c, sala_a), (c, sala_b);

    -- Não aparecem na consulta pública: futuro, vencido, retirado e restrito.
    insert into conteudos (titulo, descricao, categoria, inicio_publicacao, fim_publicacao, visibilidade, status)
    values ('Aviso futuro', 'Ainda não começou.', 'AVISO', now() + interval '1 day', now() + interval '2 days', 'PUBLICO', 'PUBLICADO'),
           ('Aviso vencido', 'Já terminou.', 'AVISO', now() - interval '3 days', now() - interval '1 day', 'PUBLICO', 'PUBLICADO'),
           ('Aviso retirado', 'Foi retirado.', 'AVISO', now() - interval '1 day', now() + interval '1 day', 'PUBLICO', 'RETIRADO'),
           ('Monitoria de Cálculo', 'Somente para a comunidade acadêmica.', 'MONITORIA', now() - interval '1 day', now() + interval '1 day', 'COMUNIDADE_ACADEMICA', 'PUBLICADO');
    insert into conteudo_local
    select id, sala_a from conteudos where titulo in ('Aviso futuro', 'Aviso vencido', 'Aviso retirado', 'Monitoria de Cálculo');
end $$;

select l.id as local_id, l.nome, b.identificador_ble
from locais l join beacons b on b.local_id = l.id
where l.bloco = 'Bloco Demonstração'
order by l.id;
