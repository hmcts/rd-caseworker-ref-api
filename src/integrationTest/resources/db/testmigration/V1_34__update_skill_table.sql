-- COT-1321: Add case-type SME skills for Probate WA onboarding.
-- Probate SME already exists as skill_id 73 (SKILL:ABA6:ProbateSME).
INSERT INTO SKILL(skill_id,skill_code,description,service_id,user_type,created_date,last_update) VALUES
	 (102,'SKILL:ABA6:IntestacySME','Intestacy SME','ABA6','CTSC',timezone('utc', now()),timezone('utc', now())),
	 (103,'SKILL:ABA6:AdmonSME','Admon SME','ABA6','CTSC',timezone('utc', now()),timezone('utc', now())),
	 (104,'SKILL:ABA6:AdColligendaBonaSME','Ad Colligenda Bona SME','ABA6','CTSC',timezone('utc', now()),timezone('utc', now()));
