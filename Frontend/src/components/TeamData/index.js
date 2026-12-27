import React, { useState, useEffect, useCallback } from 'react';
import axios from 'axios';
import "./index.scss";
import AnimatedLetters from "../AnimatedLetters";
import teamsData from "../../data/teams.json";
import positionsData from "../../data/positions.json";
import nationsData from "../../data/nations.json";

const EMPTY_FORM = {
  name: '',
  nation: '',
  position: '',
  age: '',
  mp: '',
  starts: '',
  min: '',
  goals: '',
  assists: '',
  penalties: '',
  yellowCards: '',
  redCards: '',
  expectedGoals: '',
  expectedAssists: '',
  team: ''
};

const TeamData = () => {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [playerData, setPlayerData] = useState([]);
  const [playersToShow, setPlayersToShow] = useState(10);
  const [letterClass] = useState('text-animate');

  const [showAddForm, setShowAddForm] = useState(false);
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState(null);
  const [statusMessage, setStatusMessage] = useState(null);
  const [saving, setSaving] = useState(false);

  const fetchPlayers = useCallback(() => {
    setLoading(true);
    setError(null);

    const params = new URLSearchParams(window.location.search);
    const teamValue = params.get('team');
    const nationValue = params.get('nation');
    const positionValue = params.get('position');
    const nameValue = params.get('name');

    let request = null;
    if (teamValue) {
      request = axios.get(`/api/v1/player?team=${encodeURIComponent(teamValue)}`);
    } else if (nationValue) {
      request = axios.get(`/api/v1/player?nation=${encodeURIComponent(nationValue)}`);
    } else if (positionValue) {
      request = axios.get(`/api/v1/player?position=${encodeURIComponent(positionValue)}`);
    } else if (nameValue) {
      request = axios.get(`/api/v1/player?name=${encodeURIComponent(nameValue)}`);
    } else {
      request = axios.get('/api/v1/player');
    }

    request
      .then(response => {
        setPlayerData(response.data);
        setPlayersToShow(10);
        setLoading(false);
      })
      .catch(err => {
        setError(err);
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    fetchPlayers();
  }, [fetchPlayers]);

  if (loading) {
    return <p>Loading...</p>;
  }

  if (error) {
    return <p>Error: {error.message}</p>;
  }

  const handleFormChange = (field) => (event) => {
    setFormData(prev => ({ ...prev, [field]: event.target.value }));
  };

  const buildPlayerPayload = () => {
    const numberOrNull = (value, isInteger) => {
      if (value === '' || value === null || value === undefined) return null;
      const parsed = isInteger ? Number.parseInt(value, 10) : Number.parseFloat(value);
      return Number.isNaN(parsed) ? null : parsed;
    };

    return {
      name: formData.name.trim(),
      nation: formData.nation,
      position: formData.position,
      age: numberOrNull(formData.age, true),
      mp: numberOrNull(formData.mp, true),
      starts: numberOrNull(formData.starts, true),
      min: numberOrNull(formData.min, false),
      goals: numberOrNull(formData.goals, false),
      assists: numberOrNull(formData.assists, false),
      penalties: numberOrNull(formData.penalties, false),
      yellowCards: numberOrNull(formData.yellowCards, false),
      redCards: numberOrNull(formData.redCards, false),
      expectedGoals: numberOrNull(formData.expectedGoals, false),
      expectedAssists: numberOrNull(formData.expectedAssists, false),
      team: formData.team
    };
  };

  const handleAddPlayer = (event) => {
    event.preventDefault();
    setFormError(null);
    setStatusMessage(null);

    const payload = buildPlayerPayload();

    if (!payload.name) {
      setFormError('Player name is required.');
      return;
    }
    if (!payload.team) {
      setFormError('Team is required.');
      return;
    }

    setSaving(true);
    axios.post('/api/v1/player', payload)
      .then(() => {
        setSaving(false);
        setShowAddForm(false);
        setFormData(EMPTY_FORM);
        setStatusMessage(`Player "${payload.name}" added successfully.`);
        fetchPlayers();
      })
      .catch(err => {
        setSaving(false);
        const message =
          err.response && err.response.data
            ? (typeof err.response.data === 'string' ? err.response.data : JSON.stringify(err.response.data))
            : err.message;
        setFormError(`Could not add player: ${message}`);
      });
  };

  const handleDeletePlayer = (playerName) => {
    if (!window.confirm(`Delete player "${playerName}"?`)) {
      return;
    }

    setStatusMessage(null);
    axios.delete(`/api/v1/player/${encodeURIComponent(playerName)}`)
      .then(() => {
        setStatusMessage(`Player "${playerName}" deleted successfully.`);
        setPlayerData(prev => prev.filter(player => player.name !== playerName));
      })
      .catch(err => {
        const message =
          err.response && err.response.data
            ? (typeof err.response.data === 'string' ? err.response.data : JSON.stringify(err.response.data))
            : err.message;
        setStatusMessage(`Could not delete player: ${message}`);
      });
  };

  return (
    <div className={`fade-in ${loading ? 'loading' : ''}`}>
    <div className="table-container">
      <h1 className = "page-title">
        <AnimatedLetters letterClass = {letterClass} strArray={"Player Data".split("")} idx={12}/>
      </h1>

      <div className="player-actions">
        <button
          type="button"
          className="add-player-button"
          onClick={() => {
            setShowAddForm(prev => !prev);
            setFormError(null);
          }}
        >
          {showAddForm ? 'Close Form' : 'Add Player'}
        </button>
        {statusMessage && <p className="status-message">{statusMessage}</p>}
      </div>

      {showAddForm && (
        <form className="add-player-form" onSubmit={handleAddPlayer}>
          <h2>Add New Player</h2>

          <label>
            Name
            <input
              type="text"
              value={formData.name}
              onChange={handleFormChange('name')}
              placeholder="Player name"
              required
            />
          </label>

          <label>
            Team
            <select value={formData.team} onChange={handleFormChange('team')} required>
              <option value="">Select a team</option>
              {teamsData.teams.map(team => (
                <option key={team.title} value={team.title}>{team.title}</option>
              ))}
            </select>
          </label>

          <label>
            Position
            <select value={formData.position} onChange={handleFormChange('position')}>
              <option value="">Select a position</option>
              {positionsData.positions.map(position => (
                <option key={position.search} value={position.search}>{position.title}</option>
              ))}
            </select>
          </label>

          <label>
            Nation
            <select value={formData.nation} onChange={handleFormChange('nation')}>
              <option value="">Select a nation</option>
              {nationsData.nations.map(nation => (
                <option key={nation.code} value={nation.name}>{nation.name}</option>
              ))}
            </select>
          </label>

          <label>
            Age
            <input type="number" value={formData.age} onChange={handleFormChange('age')} min="0" />
          </label>

          <label>
            Matches Played
            <input type="number" value={formData.mp} onChange={handleFormChange('mp')} min="0" />
          </label>

          <label>
            Starts
            <input type="number" value={formData.starts} onChange={handleFormChange('starts')} min="0" />
          </label>

          <label>
            Minutes Played
            <input type="number" value={formData.min} onChange={handleFormChange('min')} min="0" />
          </label>

          <label>
            Goals
            <input type="number" step="any" value={formData.goals} onChange={handleFormChange('goals')} />
          </label>

          <label>
            Assists
            <input type="number" step="any" value={formData.assists} onChange={handleFormChange('assists')} />
          </label>

          <label>
            Penalties Kicked
            <input type="number" step="any" value={formData.penalties} onChange={handleFormChange('penalties')} />
          </label>

          <label>
            Yellow Cards
            <input type="number" step="any" value={formData.yellowCards} onChange={handleFormChange('yellowCards')} />
          </label>

          <label>
            Red Cards
            <input type="number" step="any" value={formData.redCards} onChange={handleFormChange('redCards')} />
          </label>

          <label>
            Expected Goals (xG)
            <input type="number" step="any" value={formData.expectedGoals} onChange={handleFormChange('expectedGoals')} />
          </label>

          <label>
            Expected Assists (xAG)
            <input type="number" step="any" value={formData.expectedAssists} onChange={handleFormChange('expectedAssists')} />
          </label>

          {formError && <p className="form-error">{formError}</p>}

          <div className="form-buttons">
            <button type="submit" className="submit-player-button" disabled={saving}>
              {saving ? 'Saving...' : 'Save Player'}
            </button>
            <button
              type="button"
              className="cancel-player-button"
              onClick={() => {
                setShowAddForm(false);
                setFormData(EMPTY_FORM);
                setFormError(null);
              }}
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Position</th>
            <th>Age</th>
            <th>Matches Played</th>
            <th>Starts</th>
            <th>Minutes Played</th>
            <th>Goals</th>
            <th>Assists</th>
            <th>Penalties Kicked</th>
            <th>Yellow Cards</th>
            <th>Red Cards</th>
            <th>Expected Goals (xG)</th>
            <th>Expected Assists (xAG)</th>
            <th>Team</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {playerData.slice(0, playersToShow).map(player => (
            <tr key={player.name}>
              <td>{player.name}</td>
              <td>{player.position}</td>
              <td>{player.age}</td>
              <td>{player.mp}</td>
              <td>{player.starts}</td>
              <td>{player.min}</td>
              <td>{player.goals}</td>
              <td>{player.assists}</td>
              <td>{player.penalties}</td>
              <td>{player.yellowCards}</td>
              <td>{player.redCards}</td>
              <td>{player.expectedGoals}</td>
              <td>{player.expectedAssists}</td>
              <td>{player.team}</td>
              <td>
                <button
                  type="button"
                  className="delete-player-button"
                  onClick={() => handleDeletePlayer(player.name)}
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {playersToShow < playerData.length && (
        <button onClick={() => setPlayersToShow(playersToShow + 10)} style={{ marginTop: '10px', marginBottom: '10px' }} className={`show-more-button ${loading ? 'loading' : ''}`}>
          Show More
        </button>
      )}
    </div>
    </div>
  );
};

export default TeamData;
