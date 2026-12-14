import type { ReactNode } from "react";

type FormSectionProps = {
    titre: string;
    children: ReactNode;                   // les champs du groupe
};

const FormSection = ({ titre, children }: FormSectionProps) => (
    <fieldset className="form-section">
        <legend>{titre}</legend>
        {children}
    </fieldset>
);

export default FormSection;