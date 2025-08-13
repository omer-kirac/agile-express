import { useState, useRef, useEffect } from 'react';
import './Dropdown.css';

const Dropdown = ({ trigger, items, onNewClick }) => {
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef(null);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <div className="dropdown" ref={dropdownRef}>
      <button 
        className="dropdown-trigger"
        onClick={() => setIsOpen(!isOpen)}
      >
        <span className="button_top">
          {trigger}
          <span className="dropdown-arrow">▼</span>
        </span>
      </button>

      {isOpen && (
        <div className="dropdown-menu">
          <button 
            className="dropdown-new-item"
            onClick={() => {
              onNewClick();
              setIsOpen(false);
            }}
          >
            + Yeni {trigger.replace('+ ', '')}
          </button>
          
          <div className="dropdown-divider"></div>
          
          {items.length > 0 ? (
            items.map((item) => (
              <button
                key={item.id}
                className="dropdown-item"
                onClick={() => {
                  item.onClick();
                  setIsOpen(false);
                }}
              >
                {item.name}
              </button>
            ))
          ) : (
            <div className="dropdown-empty">
              Henüz {trigger.replace('+ ', '')} bulunmuyor
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default Dropdown;