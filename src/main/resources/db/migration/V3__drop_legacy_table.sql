-- 清理共用 schema 中的遗留无关表。
-- dwd_gl_ry_xffyxx 是其它项目残留在 public schema 的表，与 schedule 业务无关，确认无依赖后直接删除。
DROP TABLE IF EXISTS public.dwd_gl_ry_xffyxx;
