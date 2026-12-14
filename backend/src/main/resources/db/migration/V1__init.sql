

--
-- Name: companies; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.companies (
    id uuid NOT NULL,
    company_name character varying(255) NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    industry character varying(255),
    location character varying(255),
    updated_at timestamp(6) without time zone NOT NULL,
    website_url character varying(255),
    user_id uuid NOT NULL
);


--
-- Name: job_applications; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.job_applications (
    id uuid NOT NULL,
    applied_date date,
    created_at timestamp(6) without time zone NOT NULL,
    currency character varying(3),
    job_title character varying(100) NOT NULL,
    job_url character varying(500),
    salary_max numeric(12,2),
    salary_min numeric(12,2),
    status character varying(255),
    updated_at timestamp(6) without time zone NOT NULL,
    work_location character varying(30) NOT NULL,
    company_id uuid NOT NULL,
    user_id uuid NOT NULL,
    CONSTRAINT job_applications_status_check CHECK (((status)::text = ANY ((ARRAY['WISHLIST'::character varying, 'APPLIED'::character varying, 'INTERVIEWING'::character varying, 'OFFER_RECEIVED'::character varying, 'ACCEPTED'::character varying, 'REJECTED'::character varying, 'WITHDRAWN'::character varying, 'GHOSTED'::character varying])::text[]))),
    CONSTRAINT job_applications_work_location_check CHECK (((work_location)::text = ANY ((ARRAY['REMOTE'::character varying, 'HYBRID'::character varying, 'ON_SITE'::character varying])::text[])))
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id uuid NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    email character varying(150) NOT NULL,
    first_name character varying(50) NOT NULL,
    last_name character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    role character varying(20) NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    CONSTRAINT users_role_check CHECK (((role)::text = ANY ((ARRAY['USER'::character varying, 'ADMIN'::character varying])::text[])))
);


--
-- Name: companies companies_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.companies
    ADD CONSTRAINT companies_pkey PRIMARY KEY (id);


--
-- Name: job_applications job_applications_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications
    ADD CONSTRAINT job_applications_pkey PRIMARY KEY (id);


--
-- Name: users uk6dotkott2kjsp8vw4d0m25fb7; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk6dotkott2kjsp8vw4d0m25fb7 UNIQUE (email);


--
-- Name: companies ukhj46lf87q00ohfd02njib276u; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.companies
    ADD CONSTRAINT ukhj46lf87q00ohfd02njib276u UNIQUE (company_name);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: uk_companies_user_name_ci; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_companies_user_name_ci ON public.companies USING btree (user_id, lower((company_name)::text));


--
-- Name: job_applications fk9na8akp78w38mkoolybi83fui; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications
    ADD CONSTRAINT fk9na8akp78w38mkoolybi83fui FOREIGN KEY (company_id) REFERENCES public.companies(id);


--
-- Name: companies fk_companies_user; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.companies
    ADD CONSTRAINT fk_companies_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: job_applications fkqs2guhg7p83917vto86imuthy; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.job_applications
    ADD CONSTRAINT fkqs2guhg7p83917vto86imuthy FOREIGN KEY (user_id) REFERENCES public.users(id);




