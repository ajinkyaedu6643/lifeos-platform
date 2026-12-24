-- Users
alter table users rename column craeted_at to created_at;
update users set role = 'MEMBER' where role is null;
update users set created_at = now() where created_at is null;
alter table users alter column role set not null;
alter table users alter column created_at set not null;

-- Workspaces: the owner was only ever recorded as a membership
update workspaces w
set owner_id = m.user_id
from workspace_members m
where m.workspace_id = w.id and m.role = 'OWNER' and w.owner_id is null;
update workspaces set created_by = owner_id where created_by is null;
update workspaces set name = 'Untitled workspace' where name is null;
update workspaces set type = 'PERSONAL' where type is null;
alter table workspaces alter column name set not null;
alter table workspaces alter column type set not null;
alter table workspaces alter column description type varchar(2000);

alter table workspace_members alter column workspace_id set not null;
alter table workspace_members alter column user_id set not null;
alter table workspace_members alter column role set not null;
alter table workspace_members
    add constraint uq_workspace_members_workspace_user unique (workspace_id, user_id);
create index ix_workspace_members_user on workspace_members (user_id);

-- Parties: a bug saved the notes in place of the name, so names can be missing
update parties set name = 'Unnamed party' where name is null;
update parties set type = 'INDIVIDUAL' where type is null;
alter table parties alter column name set not null;
alter table parties alter column type set not null;
alter table parties alter column workspace_id set not null;
alter table parties alter column notes type varchar(4000);
create index ix_parties_workspace on parties (workspace_id);

create table party_roles (
    party_id bigint      not null references parties (id) on delete cascade,
    role     varchar(50) not null,
    primary key (party_id, role)
);

-- Tags belong to a workspace
alter table tags add column workspace_id bigint not null references workspaces (id);
alter table tags alter column name set not null;
create unique index uq_tags_workspace_name on tags (workspace_id, lower(name));

-- Documents
alter table documents add column original_filename varchar(255) not null;
alter table documents alter column title set not null;
alter table documents alter column content_type set not null;
alter table documents alter column file_size set not null;
alter table documents alter column storage_path set not null;
alter table documents alter column checksum set not null;
alter table documents alter column workspace_id set not null;
alter table documents alter column description type varchar(2000);
create index ix_documents_workspace on documents (workspace_id);
create index ix_documents_uploaded_by on documents (uploaded_by_id);

create table document_tags (
    document_id bigint not null references documents (id) on delete cascade,
    tag_id      bigint not null references tags (id) on delete cascade,
    primary key (document_id, tag_id)
);
create index ix_document_tags_tag on document_tags (tag_id);

-- Timeline: record who acted. The checks Hibernate generated list every enum
-- value, so each new module would have to rewrite them; the application owns these.
alter table timeline_events drop constraint if exists timeline_events_event_type_check;
alter table timeline_events drop constraint if exists timeline_events_entity_type_check;
alter table timeline_events add column actor_id bigint references users (id);
create index ix_timeline_events_workspace on timeline_events (workspace_id, id desc);
