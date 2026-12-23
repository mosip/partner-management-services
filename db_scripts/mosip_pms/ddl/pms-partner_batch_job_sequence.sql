-- This is required by Spring Batch framework (Spring Batch 6 names the job instance sequence batch_job_instance_seq)

create sequence pms.batch_step_execution_seq maxvalue 9223372036854775807 no cycle;
create sequence pms.batch_job_execution_seq maxvalue 9223372036854775807 no cycle;
create sequence pms.batch_job_instance_seq maxvalue 9223372036854775807 no cycle;