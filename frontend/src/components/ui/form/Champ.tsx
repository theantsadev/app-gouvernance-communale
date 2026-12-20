import type { ReactNode } from "react";
import "../../../assets/css/form-style.css";

type ChampProps = {
    field: string;
    label: string;
    required?: boolean;
    message?: string;
    children: ReactNode;                   // le contrôle : input, select...
};

const Champ = ({ field, label, required = false, message, children }: ChampProps) => (
    <div className="form-champ">
        <label htmlFor={field}>
            {label}
            {required && <span className="form-obligatoire" aria-hidden="true"> *</span>}
        </label>
        {children}
        {message && <span id={`${field}-erreur`} className="form-erreur-champ">{message}</span>}
    </div>
);

export default Champ;